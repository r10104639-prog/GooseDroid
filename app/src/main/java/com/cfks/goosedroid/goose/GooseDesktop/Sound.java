/**
 * @Author 
 * @AIDE AIDE+
*/
package com.cfks.goosedroid.goose.GooseDesktop;

import android.content.*;
import android.content.res.*;
import android.media.*;
import android.util.*;
import com.cfks.goosedroid.goose.GooseDesktop.Sound;
import java.io.*;
import java.util.*;
import jiesheng.*;
import com.cfks.goosedroid.MainActivity; // 导入 MainActivity

public class Sound {

    private static MediaPlayer honkBiteSoundPlayer;
    private static MediaPlayer musicPlayer;
    private static MediaPlayer environmentSoundsPlayer;
    private static MediaPlayer[] patSoundPool;
    private static Context context;
    private static boolean SilenceSounds = false;

    // 初始化方法
    public static void Init(Context appContext, boolean SilenceSounds) {
        context = appContext;
        Sound.SilenceSounds = SilenceSounds;
        
        // 获取根路径
        File rootPath = MainActivity.rootPath;
        
        // 初始化 honkBiteSoundPlayer
        honkBiteSoundPlayer = createMediaPlayerFromFile(new File(rootPath, "Sound/NotEmbedded/Honk1.mp3"));

        // 初始化 patSoundPool
        File[] patSources = new File[]{
            new File(rootPath, "Sound/Pat1.mp3"),
            new File(rootPath, "Sound/Pat2.mp3"),
            new File(rootPath, "Sound/Pat3.mp3")
        };
        patSoundPool = new MediaPlayer[patSources.length];
        for (int i = 0; i < patSources.length; i++) {
            patSoundPool[i] = createMediaPlayerFromFile(patSources[i]);
        }

        // 初始化环境音效播放器
        environmentSoundsPlayer = createMediaPlayerFromFile(new File(rootPath, "Sound/NotEmbedded/MudSquith.mp3"));

        // 初始化音乐播放器
        File musicFile = new File(rootPath, "Sound/Music/Music.mp3");
        musicPlayer = createMediaPlayerFromFile(musicFile);
        if (musicPlayer != null) {
            musicPlayer.setLooping(true);
            setVolume(musicPlayer, 0.5f);
            musicPlayer.start();
        }
    }

    // 播放 Pat 声音
    public static void PlayPat() {
        int num = new Random().nextInt(patSoundPool.length);
        MediaPlayer soundPlayer = patSoundPool[num];
        if (soundPlayer != null && !SilenceSounds) {
            soundPlayer.seekTo(0);
            soundPlayer.start();
        }
    }

    // 播放 HONCC 声音
    public static void HONCC() {
        int num = new Random().nextInt(4);
        if (honkBiteSoundPlayer != null) {
            honkBiteSoundPlayer.stop();
            honkBiteSoundPlayer.release();
        }
        File rootPath = MainActivity.rootPath;
        honkBiteSoundPlayer = createMediaPlayerFromFile(new File(rootPath, "Sound/NotEmbedded/Honk" + (num + 1) + ".mp3"));
        if (honkBiteSoundPlayer != null && !SilenceSounds) {
            setVolume(honkBiteSoundPlayer, 0.8f);
            honkBiteSoundPlayer.start();
        }
    }

    // 播放 CHOMP 声音
    public static void CHOMP() {
        if (honkBiteSoundPlayer != null) {
            honkBiteSoundPlayer.stop();
            honkBiteSoundPlayer.release();
        }
        File rootPath = MainActivity.rootPath;
        honkBiteSoundPlayer = createMediaPlayerFromFile(new File(rootPath, "Sound/NotEmbedded/BITE.mp3"));
        if (honkBiteSoundPlayer != null && !SilenceSounds) {
            setVolume(honkBiteSoundPlayer, 0.07f);
            honkBiteSoundPlayer.start();
        }
    }

    // 播放 MudSquith 声音
    public static void PlayMudSquith() {
        if (environmentSoundsPlayer != null && !SilenceSounds) {
            environmentSoundsPlayer.seekTo(0);
            environmentSoundsPlayer.start();
        }
    }

    // 设置音量
    private static void setVolume(MediaPlayer mediaPlayer, float volume) {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volume, volume);
        }
    }

    // 从 File 对象创建 MediaPlayer
    private static MediaPlayer createMediaPlayerFromFile(File audioFile) {
        try {
            if (!audioFile.exists()) {
                Log.e("Sound", "Audio file not found: " + audioFile.getAbsolutePath());
                return null;
            }
            
            MediaPlayer mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(audioFile.getAbsolutePath());
            mediaPlayer.prepare();
            return mediaPlayer;
        } catch (IOException e) {
            Log.e("Sound", "Error loading sound file: " + audioFile.getAbsolutePath(), e);
            e.printStackTrace();
            return null;
        }
    }
}