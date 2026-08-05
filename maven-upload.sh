#!/bin/bash

# Maven 上传脚本
# 使用方法: ./maven-upload.sh

# 注意：不使用 set -e，而是手动处理错误
set -o pipefail

SERVER="https://mvn.cfknb.vip"
USERNAME=""
PASSWORD=""

GROUP_ID=""
ARTIFACT_ID=""
VERSION=""
PACKAGING="jar"
NAME=""
DESCRIPTION=""
FILE_PATH=""
SOURCES_FILE=""

# 存储依赖项
DEPENDENCIES=()

COLOR_RED='\033[0;31m'
COLOR_GREEN='\033[0;32m'
COLOR_YELLOW='\033[0;33m'
COLOR_BLUE='\033[0;34m'
COLOR_MAGENTA='\033[0;35m'
COLOR_CYAN='\033[0;36m'
COLOR_RESET='\033[0m'

print_error() { echo -e "${COLOR_RED}✗ $1${COLOR_RESET}" >&2; }
print_success() { echo -e "${COLOR_GREEN}✓ $1${COLOR_RESET}"; }
print_info() { echo -e "${COLOR_BLUE}ℹ $1${COLOR_RESET}"; }
print_warning() { echo -e "${COLOR_YELLOW}⚠ $1${COLOR_RESET}"; }
print_header() { echo -e "${COLOR_CYAN}▶ $1${COLOR_RESET}"; }
print_dependency() { echo -e "${COLOR_MAGENTA}  • $1${COLOR_RESET}"; }

check_commands() {
    local missing=0
    for cmd in curl md5sum sha1sum sha256sum sha512sum base64; do
        if ! command -v $cmd &> /dev/null; then
            print_error "$cmd 未安装，请先安装"
            missing=1
        fi
    done
    if [[ $missing -eq 1 ]]; then
        exit 1
    fi
}

get_auth() {
    read -p "请输入用户名: " USERNAME
    while [[ -z "$USERNAME" ]]; do
        print_error "用户名不能为空"
        read -p "请输入用户名: " USERNAME
    done

    read -s -p "请输入密码: " PASSWORD
    echo ""
    while [[ -z "$PASSWORD" ]]; do
        print_error "密码不能为空"
        read -s -p "请输入密码: " PASSWORD
        echo ""
    done
}

build_auth_header() {
    local auth_string="${USERNAME}:${PASSWORD}"
    local encoded=$(echo -n "$auth_string" | base64)
    echo "xBasic $encoded"
}

get_metadata() {
    read -p "Group ID (例如 com.s5droid): " GROUP_ID
    while [[ -z "$GROUP_ID" ]]; do
        print_error "Group ID 不能为空"
        read -p "Group ID: " GROUP_ID
    done

    read -p "Artifact ID (例如 core): " ARTIFACT_ID
    while [[ -z "$ARTIFACT_ID" ]]; do
        print_error "Artifact ID 不能为空"
        read -p "Artifact ID: " ARTIFACT_ID
    done

    read -p "版本号 (例如 1.0.0): " VERSION
    while [[ -z "$VERSION" ]]; do
        print_error "版本号不能为空"
        read -p "版本号: " VERSION
    done

    read -p "打包类型 [jar/aar]: " input_packaging
    if [[ -n "$input_packaging" ]]; then
        PACKAGING="$input_packaging"
    fi

    read -p "名称 (可选): " NAME
    read -p "描述 (可选): " DESCRIPTION
}

get_files() {
    read -p "主文件路径 (jar/aar): " FILE_PATH
    while [[ -z "$FILE_PATH" ]]; do
        print_error "文件路径不能为空"
        read -p "主文件路径: " FILE_PATH
    done

    if [[ ! -f "$FILE_PATH" ]]; then
        print_error "文件不存在: $FILE_PATH"
        exit 1
    fi

    read -p "源码文件路径 (可选, 留空跳过): " SOURCES_FILE
    if [[ -n "$SOURCES_FILE" && ! -f "$SOURCES_FILE" ]]; then
        print_warning "源码文件不存在: $SOURCES_FILE"
        SOURCES_FILE=""
    fi
}

# 解析依赖字符串，格式: groupId:artifactId:version
parse_dependency() {
    local dep="$1"
    # 移除可能的引号和空格
    dep=$(echo "$dep" | sed "s/^['\"]//;s/['\"]$//" | xargs)
    
    # 尝试匹配 groupId:artifactId:version 格式
    if [[ "$dep" =~ ^([a-zA-Z0-9._-]+):([a-zA-Z0-9._-]+):([a-zA-Z0-9._-]+)$ ]]; then
        echo "${BASH_REMATCH[1]}|${BASH_REMATCH[2]}|${BASH_REMATCH[3]}"
        return 0
    else
        return 1
    fi
}

# 显示依赖管理菜单
manage_dependencies() {
    while true; do
        echo ""
        print_header "依赖项管理"
        echo ""
        
        if [[ ${#DEPENDENCIES[@]} -eq 0 ]]; then
            print_info "当前没有依赖项"
        else
            echo -e "${COLOR_CYAN}已添加的依赖项 (${#DEPENDENCIES[@]}):${COLOR_RESET}"
            for i in "${!DEPENDENCIES[@]}"; do
                local dep="${DEPENDENCIES[$i]}"
                IFS='|' read -ra parts <<< "$dep"
                printf "  ${COLOR_GREEN}%2d${COLOR_RESET}. ${COLOR_MAGENTA}%s${COLOR_RESET}:${COLOR_BLUE}%s${COLOR_RESET}:${COLOR_YELLOW}%s${COLOR_RESET}\n" \
                    $((i+1)) "${parts[0]}" "${parts[1]}" "${parts[2]}"
            done
        fi
        
        echo ""
        echo "请选择操作:"
        echo "  1) 添加依赖 (单个)"
        echo "  2) 批量添加依赖 (逗号分隔)"
        echo "  3) 添加依赖 (从Gradle格式)"
        echo "  4) 删除依赖"
        echo "  5) 清空所有依赖"
        echo "  6) 导入依赖列表 (从文件)"
        echo "  7) 导出依赖列表 (到文件)"
        echo "  0) 返回主菜单"
        echo ""
        
        read -p "请输入选项 [0-7]: " choice
        
        case "$choice" in
            1) add_single_dependency ;;
            2) add_bulk_dependencies ;;
            3) add_gradle_dependency ;;
            4) remove_dependency ;;
            5) clear_all_dependencies ;;
            6) import_dependencies ;;
            7) export_dependencies ;;
            0) break ;;
            *) print_error "无效选项" ;;
        esac
    done
}

# 添加单个依赖
add_single_dependency() {
    echo ""
    print_info "添加单个依赖"
    echo "格式: groupId:artifactId:version"
    echo "示例: androidx.appcompat:appcompat:1.2.0"
    echo ""
    
    read -p "请输入依赖: " dep
    
    if [[ -z "$dep" ]]; then
        print_error "依赖不能为空"
        return 1
    fi
    
    local parsed=$(parse_dependency "$dep" 2>/dev/null)
    if [[ $? -eq 0 && -n "$parsed" ]]; then
        # 检查是否已存在
        local exists=false
        for existing in "${DEPENDENCIES[@]}"; do
            if [[ "$existing" == "$parsed" ]]; then
                exists=true
                break
            fi
        done
        
        if [[ "$exists" == "true" ]]; then
            print_warning "依赖已存在: $dep"
        else
            DEPENDENCIES+=("$parsed")
            print_success "已添加依赖: $dep"
        fi
    else
        print_error "格式错误，请使用 groupId:artifactId:version 格式"
        return 1
    fi
}

# 批量添加依赖
add_bulk_dependencies() {
    echo ""
    print_info "批量添加依赖"
    echo "用逗号分隔多个依赖"
    echo "示例: androidx.appcompat:appcompat:1.2.0,androidx.annotation:annotation:1.1.0"
    echo ""
    
    read -p "请输入依赖列表: " deps
    
    if [[ -z "$deps" ]]; then
        print_error "依赖列表不能为空"
        return 1
    fi
    
    # 按逗号分割
    local IFS=','
    local dep_array=($deps)
    
    local added=0
    local failed=0
    local skipped=0
    
    for dep in "${dep_array[@]}"; do
        # 去除首尾空格
        dep=$(echo "$dep" | xargs)
        if [[ -z "$dep" ]]; then
            continue
        fi
        
        local parsed=$(parse_dependency "$dep" 2>/dev/null)
        if [[ $? -eq 0 && -n "$parsed" ]]; then
            local exists=false
            for existing in "${DEPENDENCIES[@]}"; do
                if [[ "$existing" == "$parsed" ]]; then
                    exists=true
                    break
                fi
            done
            
            if [[ "$exists" == "false" ]]; then
                DEPENDENCIES+=("$parsed")
                print_success "已添加: $dep"
                ((added++))
            else
                print_warning "依赖已存在，跳过: $dep"
                ((skipped++))
            fi
        else
            print_error "格式错误: $dep"
            ((failed++))
        fi
    done
    
    echo ""
    print_info "添加完成: 成功 $added 个, 跳过 $skipped 个, 失败 $failed 个"
    
    if [[ $failed -gt 0 ]]; then
        print_warning "有 $failed 个依赖格式错误，请检查后重试"
    fi
}

# 添加Gradle格式依赖
add_gradle_dependency() {
    echo ""
    print_info "从Gradle格式添加依赖"
    echo "支持格式:"
    echo "  implementation 'groupId:artifactId:version'"
    echo "  api 'groupId:artifactId:version'"
    echo "  implementation groupId:artifactId:version"
    echo ""
    
    read -p "请输入Gradle依赖: " gradle_dep
    
    if [[ -z "$gradle_dep" ]]; then
        print_error "依赖不能为空"
        return 1
    fi
    
    # 提取 groupId:artifactId:version
    local dep=$(echo "$gradle_dep" | sed -n "s/.*['\"]\\([^'\"]*\\)['\"].*/\\1/p")
    if [[ -z "$dep" ]]; then
        dep=$(echo "$gradle_dep" | sed -n "s/.*\\([a-zA-Z0-9._-]\\+:[a-zA-Z0-9._-]\\+:[a-zA-Z0-9._-]\\+\\).*/\\1/p")
    fi
    if [[ -z "$dep" ]]; then
        dep="$gradle_dep"
    fi
    
    local parsed=$(parse_dependency "$dep" 2>/dev/null)
    if [[ $? -eq 0 && -n "$parsed" ]]; then
        local exists=false
        for existing in "${DEPENDENCIES[@]}"; do
            if [[ "$existing" == "$parsed" ]]; then
                exists=true
                break
            fi
        done
        
        if [[ "$exists" == "true" ]]; then
            print_warning "依赖已存在: $dep"
        else
            DEPENDENCIES+=("$parsed")
            print_success "已添加依赖: $dep"
        fi
    else
        print_error "格式错误: $dep"
        return 1
    fi
}

# 删除依赖
remove_dependency() {
    if [[ ${#DEPENDENCIES[@]} -eq 0 ]]; then
        print_warning "没有依赖项可删除"
        return 1
    fi
    
    echo ""
    print_info "选择要删除的依赖"
    for i in "${!DEPENDENCIES[@]}"; do
        local dep="${DEPENDENCIES[$i]}"
        IFS='|' read -ra parts <<< "$dep"
        printf "  ${COLOR_GREEN}%2d${COLOR_RESET}. ${COLOR_MAGENTA}%s${COLOR_RESET}:${COLOR_BLUE}%s${COLOR_RESET}:${COLOR_YELLOW}%s${COLOR_RESET}\n" \
            $((i+1)) "${parts[0]}" "${parts[1]}" "${parts[2]}"
    done
    
    echo ""
    read -p "请输入要删除的编号 (多个用逗号分隔): " indices
    
    if [[ -z "$indices" ]]; then
        print_warning "未选择任何编号"
        return 1
    fi
    
    local IFS=','
    local index_array=($indices)
    
    # 从后往前删除，避免索引变化
    local sorted_indices=($(printf '%s\n' "${index_array[@]}" | sort -nr))
    
    for idx in "${sorted_indices[@]}"; do
        idx=$((idx-1))
        if [[ $idx -ge 0 && $idx -lt ${#DEPENDENCIES[@]} ]]; then
            local dep="${DEPENDENCIES[$idx]}"
            unset 'DEPENDENCIES[$idx]'
            print_success "已删除: $dep"
        else
            print_error "无效编号: $((idx+1))"
        fi
    done
    
    # 重建数组
    DEPENDENCIES=("${DEPENDENCIES[@]}")
}

# 清空所有依赖
clear_all_dependencies() {
    if [[ ${#DEPENDENCIES[@]} -eq 0 ]]; then
        print_warning "没有依赖项可清空"
        return 1
    fi
    
    echo ""
    read -p "确定要清空所有 ${#DEPENDENCIES[@]} 个依赖吗? [y/N]: " confirm
    if [[ "$confirm" == "y" || "$confirm" == "Y" ]]; then
        DEPENDENCIES=()
        print_success "已清空所有依赖"
    else
        print_info "已取消"
    fi
}

# 导入依赖
import_dependencies() {
    echo ""
    read -p "请输入文件路径: " import_file
    
    if [[ -z "$import_file" ]]; then
        print_error "文件路径不能为空"
        return 1
    fi
    
    if [[ ! -f "$import_file" ]]; then
        print_error "文件不存在: $import_file"
        return 1
    fi
    
    local added=0
    local failed=0
    
    while IFS= read -r line; do
        # 跳过空行和注释
        line=$(echo "$line" | xargs)
        if [[ -z "$line" || "$line" =~ ^# ]]; then
            continue
        fi
        
        # 移除Gradle格式
        local dep=$(echo "$line" | sed -n "s/.*['\"]\\([^'\"]*\\)['\"].*/\\1/p")
        if [[ -z "$dep" ]]; then
            dep=$(echo "$line" | sed -n "s/.*\\([a-zA-Z0-9._-]\\+:[a-zA-Z0-9._-]\\+:[a-zA-Z0-9._-]\\+\\).*/\\1/p")
        fi
        if [[ -z "$dep" ]]; then
            dep="$line"
        fi
        
        local parsed=$(parse_dependency "$dep" 2>/dev/null)
        if [[ $? -eq 0 && -n "$parsed" ]]; then
            local exists=false
            for existing in "${DEPENDENCIES[@]}"; do
                if [[ "$existing" == "$parsed" ]]; then
                    exists=true
                    break
                fi
            done
            
            if [[ "$exists" == "false" ]]; then
                DEPENDENCIES+=("$parsed")
                ((added++))
            fi
        else
            print_error "格式错误: $dep"
            ((failed++))
        fi
    done < "$import_file"
    
    echo ""
    print_info "导入完成: 成功 $added 个, 失败 $failed 个"
}

# 导出依赖
export_dependencies() {
    if [[ ${#DEPENDENCIES[@]} -eq 0 ]]; then
        print_warning "没有依赖项可导出"
        return 1
    fi
    
    echo ""
    read -p "请输入导出文件路径: " export_file
    
    if [[ -z "$export_file" ]]; then
        print_error "文件路径不能为空"
        return 1
    fi
    
    # 检查文件是否存在
    if [[ -f "$export_file" ]]; then
        read -p "文件已存在，是否覆盖? [y/N]: " confirm
        if [[ "$confirm" != "y" && "$confirm" != "Y" ]]; then
            print_info "已取消导出"
            return 1
        fi
    fi
    
    {
        echo "# Maven Dependencies"
        echo "# Generated: $(date)"
        echo ""
        for dep in "${DEPENDENCIES[@]}"; do
            IFS='|' read -ra parts <<< "$dep"
            echo "${parts[0]}:${parts[1]}:${parts[2]}"
        done
    } > "$export_file"
    
    print_success "已导出到: $export_file"
}

# 生成POM文件中的依赖部分
generate_dependencies_xml() {
    if [[ ${#DEPENDENCIES[@]} -eq 0 ]]; then
        echo ""
        return 0
    fi
    
    local deps_xml="
  <dependencies>"
    
    for dep in "${DEPENDENCIES[@]}"; do
        IFS='|' read -ra parts <<< "$dep"
        deps_xml="${deps_xml}
    <dependency>
      <groupId>${parts[0]}</groupId>
      <artifactId>${parts[1]}</artifactId>
      <version>${parts[2]}</version>
    </dependency>"
    done
    
    deps_xml="${deps_xml}
  </dependencies>"
    
    echo "$deps_xml"
    return 0
}

upload_file() {
    local local_file="$1"
    local remote_path="$2"
    local auth_header="$3"
    local content_type="${4:-application/octet-stream}"
    local full_url="${SERVER}/${remote_path}"

    print_info "上传: ${remote_path}"
    local response=$(curl -s -w "\n%{http_code}" -X PUT "$full_url" \
        -H "Authorization: $auth_header" \
        -H "Content-Type: $content_type" \
        --data-binary "@$local_file")

    local http_code=$(echo "$response" | tail -n1)
    local body=$(echo "$response" | sed '$d')

    if [[ "$http_code" != "201" && "$http_code" != "200" ]]; then
        print_error "上传失败 (HTTP $http_code): $remote_path"
        echo "$body"
        return 1
    fi
    print_success "上传成功: $(basename $remote_path)"
    return 0
}

upload_content() {
    local content="$1"
    local remote_path="$2"
    local auth_header="$3"
    local content_type="${4:-application/octet-stream}"
    local full_url="${SERVER}/${remote_path}"

    print_info "上传: ${remote_path}"
    local response=$(curl -s -w "\n%{http_code}" -X PUT "$full_url" \
        -H "Authorization: $auth_header" \
        -H "Content-Type: $content_type" \
        --data-binary "$content")

    local http_code=$(echo "$response" | tail -n1)
    local body=$(echo "$response" | sed '$d')

    if [[ "$http_code" != "201" && "$http_code" != "200" ]]; then
        print_error "上传失败 (HTTP $http_code): $remote_path"
        echo "$body"
        return 1
    fi
    print_success "上传成功: $(basename $remote_path)"
    return 0
}

calculate_checksum() {
    local file="$1"
    local algo="$2"
    local output="${file}.${algo}"

    case "$algo" in
        md5)    md5sum "$file" | cut -d' ' -f1 > "$output" ;;
        sha1)   sha1sum "$file" | cut -d' ' -f1 > "$output" ;;
        sha256) sha256sum "$file" | cut -d' ' -f1 > "$output" ;;
        sha512) sha512sum "$file" | cut -d' ' -f1 > "$output" ;;
    esac
}

upload_artifact() {
    local file="$1"
    local remote_base="$2"
    local auth_header="$3"

    if [[ -z "$file" || ! -f "$file" ]]; then
        return 0
    fi

    local filename=$(basename "$file")
    print_info "处理: $filename"

    for algo in md5 sha1 sha256 sha512; do
        calculate_checksum "$file" "$algo"
    done

    upload_file "$file" "$remote_base" "$auth_header"

    for algo in md5 sha1 sha256 sha512; do
        local sum_file="${file}.${algo}"
        if [[ -f "$sum_file" ]]; then
            local remote_sum="${remote_base}.${algo}"
            upload_file "$sum_file" "$remote_sum" "$auth_header" "text/plain"
            rm -f "$sum_file"
        fi
    done
}

generate_pom() {
    local auth_header=$(build_auth_header)
    local group_path=$(echo "$GROUP_ID" | tr '.' '/')
    local pom_path="${group_path}/${ARTIFACT_ID}/${VERSION}/${ARTIFACT_ID}-${VERSION}.pom"

    echo ""
    print_info "生成 POM 文件..."
    echo "  当前依赖数量: ${#DEPENDENCIES[@]}"
    
    # 显示依赖列表
    if [[ ${#DEPENDENCIES[@]} -gt 0 ]]; then
        echo "  依赖列表:"
        for dep in "${DEPENDENCIES[@]}"; do
            IFS='|' read -ra parts <<< "$dep"
            echo "    - ${parts[0]}:${parts[1]}:${parts[2]}"
        done
    fi

    local pom_content="<?xml version=\"1.0\" encoding=\"UTF-8\"?>
<project xmlns=\"http://maven.apache.org/POM/4.0.0\"
         xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"
         xsi:schemaLocation=\"http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd\">
  <modelVersion>4.0.0</modelVersion>
  <groupId>${GROUP_ID}</groupId>
  <artifactId>${ARTIFACT_ID}</artifactId>
  <version>${VERSION}</version>
  <packaging>${PACKAGING}</packaging>"

    if [[ -n "$NAME" ]]; then
        pom_content="${pom_content}
  <name>${NAME}</name>"
    fi
    if [[ -n "$DESCRIPTION" ]]; then
        pom_content="${pom_content}
  <description>${DESCRIPTION}</description>"
    fi

    # 添加依赖部分
    local deps_xml=$(generate_dependencies_xml)
    if [[ -n "$deps_xml" ]]; then
        echo "  添加依赖到 POM"
        pom_content="${pom_content}${deps_xml}"
    else
        echo "  没有依赖需要添加"
    fi

    pom_content="${pom_content}
</project>"

    echo "  POM 内容预览 (依赖部分):"
    echo "$pom_content" | grep -A 20 "<dependencies>" || echo "  没有依赖部分"

    print_info "上传 POM: ${pom_path}"
    
    upload_content "$pom_content" "$pom_path" "$auth_header" "application/xml; charset=utf-8"

    # 上传 POM 校验和
    local temp_file=$(mktemp)
    echo -n "$pom_content" > "$temp_file"
    
    for algo in md5 sha1 sha256 sha512; do
        local sum_file="${temp_file}.${algo}"
        case "$algo" in
            md5)    md5sum "$temp_file" | cut -d' ' -f1 > "$sum_file" ;;
            sha1)   sha1sum "$temp_file" | cut -d' ' -f1 > "$sum_file" ;;
            sha256) sha256sum "$temp_file" | cut -d' ' -f1 > "$sum_file" ;;
            sha512) sha512sum "$temp_file" | cut -d' ' -f1 > "$sum_file" ;;
        esac
        
        if [[ -f "$sum_file" ]]; then
            local remote_sum="${pom_path}.${algo}"
            upload_file "$sum_file" "$remote_sum" "$auth_header" "text/plain"
            rm -f "$sum_file"
        fi
    done
    
    rm -f "$temp_file"
    echo "  POM 上传完成"
}

generate_metadata() {
    local auth_header=$(build_auth_header)
    local group_path=$(echo "$GROUP_ID" | tr '.' '/')
    local metadata_path="${group_path}/${ARTIFACT_ID}/maven-metadata.xml"

    print_info "生成 Maven Metadata: ${metadata_path}"

    # 尝试获取现有版本列表
    local versions=("$VERSION")
    local existing_versions=$(curl -s -H "Authorization: $auth_header" "${SERVER}/${metadata_path}" 2>/dev/null || echo "")
    
    if [[ -n "$existing_versions" && "$existing_versions" != *"404"* ]]; then
        # 从现有 metadata 提取版本
        local extracted=$(echo "$existing_versions" | grep -o '<version>[^<]*</version>' | sed 's/<version>//g' | sed 's/<\/version>//g' || echo "")
        if [[ -n "$extracted" ]]; then
            versions=($(echo "$extracted" | sort -u))
            # 如果版本已存在则跳过，否则添加
            if ! echo "${versions[@]}" | grep -q "^${VERSION}$"; then
                versions+=("$VERSION")
            fi
        fi
    fi

    # 排序版本
    local sorted_versions=($(printf '%s\n' "${versions[@]}" | sort -V))

    # 构建 metadata
    local metadata_content="<?xml version=\"1.0\" encoding=\"UTF-8\"?>
<metadata>
  <groupId>${GROUP_ID}</groupId>
  <artifactId>${ARTIFACT_ID}</artifactId>
  <version>${VERSION}</version>
  <versions>"

    for v in "${sorted_versions[@]}"; do
        metadata_content="${metadata_content}
    <version>${v}</version>"
    done

    local last_updated=$(date -u +"%Y%m%d%H%M%S")
    metadata_content="${metadata_content}
  </versions>
  <lastUpdated>${last_updated}</lastUpdated>
</metadata>"

    upload_content "$metadata_content" "$metadata_path" "$auth_header" "application/xml; charset=utf-8"

    # 上传 metadata 校验和
    local temp_file=$(mktemp)
    echo -n "$metadata_content" > "$temp_file"
    
    for algo in md5 sha1 sha256 sha512; do
        local sum_file="${temp_file}.${algo}"
        case "$algo" in
            md5)    md5sum "$temp_file" | cut -d' ' -f1 > "$sum_file" ;;
            sha1)   sha1sum "$temp_file" | cut -d' ' -f1 > "$sum_file" ;;
            sha256) sha256sum "$temp_file" | cut -d' ' -f1 > "$sum_file" ;;
            sha512) sha512sum "$temp_file" | cut -d' ' -f1 > "$sum_file" ;;
        esac
        
        if [[ -f "$sum_file" ]]; then
            local remote_sum="${metadata_path}.${algo}"
            upload_file "$sum_file" "$remote_sum" "$auth_header" "text/plain"
            rm -f "$sum_file"
        fi
    done
    
    rm -f "$temp_file"
}

main() {
    echo -e "${COLOR_BLUE}========================================${COLOR_RESET}"
    echo -e "${COLOR_BLUE}       Maven 制品上传工具${COLOR_RESET}"
    echo -e "${COLOR_BLUE}========================================${COLOR_RESET}"
    echo ""

    check_commands
    get_auth
    echo ""
    get_metadata
    echo ""
    
    # 显示依赖管理菜单
    manage_dependencies
    
    echo ""
    get_files
    echo ""

    local group_path=$(echo "$GROUP_ID" | tr '.' '/')
    local version_path="${group_path}/${ARTIFACT_ID}/${VERSION}"
    local main_file="${ARTIFACT_ID}-${VERSION}.${PACKAGING}"
    local main_remote_path="${version_path}/${main_file}"

    print_info "发布信息摘要:"
    echo "  用户名:      $USERNAME"
    echo "  Group ID:    $GROUP_ID"
    echo "  Artifact ID: $ARTIFACT_ID"
    echo "  Version:     $VERSION"
    echo "  Packaging:   $PACKAGING"
    echo "  主文件:      $FILE_PATH"
    [[ -n "$SOURCES_FILE" ]] && echo "  源码文件:    $SOURCES_FILE"
    
    if [[ ${#DEPENDENCIES[@]} -gt 0 ]]; then
        echo "  依赖项:      ${#DEPENDENCIES[@]} 个"
        for dep in "${DEPENDENCIES[@]}"; do
            IFS='|' read -ra parts <<< "$dep"
            echo "    - ${parts[0]}:${parts[1]}:${parts[2]}"
        done
    fi
    
    echo ""
    echo "  上传文件:"
    echo "    ${main_remote_path}"
    echo "    ${version_path}/${ARTIFACT_ID}-${VERSION}.pom"
    echo "    ${group_path}/${ARTIFACT_ID}/maven-metadata.xml"
    echo ""

    read -p "确认上传? [y/N]: " confirm
    if [[ "$confirm" != "y" && "$confirm" != "Y" ]]; then
        print_warning "已取消上传"
        exit 0
    fi

    echo ""
    local auth_header=$(build_auth_header)

    upload_artifact "$FILE_PATH" "$main_remote_path" "$auth_header"

    if [[ -n "$SOURCES_FILE" ]]; then
        echo ""
        local sources_file="${ARTIFACT_ID}-${VERSION}-sources.jar"
        local sources_remote_path="${version_path}/${sources_file}"
        upload_artifact "$SOURCES_FILE" "$sources_remote_path" "$auth_header"
    fi

    echo ""
    generate_pom

    echo ""
    generate_metadata

    echo ""
    print_success "全部完成! 🎉"
    echo ""
    echo "引用方式:"
    echo "  <dependency>"
    echo "    <groupId>${GROUP_ID}</groupId>"
    echo "    <artifactId>${ARTIFACT_ID}</artifactId>"
    echo "    <version>${VERSION}</version>"
    echo "  </dependency>"
    
    if [[ ${#DEPENDENCIES[@]} -gt 0 ]]; then
        echo ""
        echo "此 POM 包含以下依赖:"
        for dep in "${DEPENDENCIES[@]}"; do
            IFS='|' read -ra parts <<< "$dep"
            echo "  - ${parts[0]}:${parts[1]}:${parts[2]}"
        done
    fi
    
    echo ""
    echo "仓库地址: ${SERVER}"
}

main "$@"