// 项目信息
var ProjectInfo = {
    _defaults: null,
    _customData: { name: null, author: null, uuid: null },
    
    _getDefaults: function() {
        if (this._defaults === null) {
            this._defaults = {
                name: '未命名项目',
                author: '未知作者',
                uuid: '无UUID'
            };
        }
        return this._defaults;
    },
    
    set: function(name, author, uuid) {
        if (name !== undefined && name !== null) this._customData.name = name;
        if (author !== undefined && author !== null) this._customData.author = author;
        if (uuid !== undefined && uuid !== null) this._customData.uuid = uuid;
        return this.get();
    },
    
    setName: function(name) {
        this._customData.name = name || null;
        return this;
    },
    
    setAuthor: function(author) {
        this._customData.author = author || null;
        return this;
    },
    
    setUUID: function(uuid) {
        this._customData.uuid = uuid || null;
        return this;
    },
    
    setData: function(data) {
        if (data.name !== undefined) this._customData.name = data.name || null;
        if (data.author !== undefined) this._customData.author = data.author || null;
        if (data.uuid !== undefined) this._customData.uuid = data.uuid || null;
        return this.get();
    },
    
    get: function() {
        var defaults = this._getDefaults();
        return {
            name: this._customData.name !== null ? this._customData.name : defaults.name,
            author: this._customData.author !== null ? this._customData.author : defaults.author,
            uuid: this._customData.uuid !== null ? this._customData.uuid : defaults.uuid
        };
    },
    
    getName: function() {
        var val = this._customData.name;
        return val !== null ? val : this._getDefaults().name;
    },
    
    getAuthor: function() {
        var val = this._customData.author;
        return val !== null ? val : this._getDefaults().author;
    },
    
    getUUID: function() {
        var val = this._customData.uuid;
        return val !== null ? val : this._getDefaults().uuid;
    },
    
    reset: function() {
        this._customData.name = null;
        this._customData.author = null;
        this._customData.uuid = null;
        return this.get();
    },
    
    hasCustomValue: function() {
        return this._customData.name !== null || 
               this._customData.author !== null || 
               this._customData.uuid !== null;
    },
    
    toJSON: function() {
        return JSON.stringify(this.get());
    },
    
    toPrettyJSON: function() {
        return JSON.stringify(this.get(), null, 2);
    },
    
    getDefaults: function() {
        return this._getDefaults();
    }
};

var GooseShared = {
    InjectionPoints: {
        PostModLoadEventHandler: null,
        PreTickEventHandler: null,
        PostTickEventHandler: null,
        PreUpdateRigEventHandler: null,
        PostUpdateRigEventHandler: null,
        PreRenderEventHandler: null,
        PostRenderEventHandler: null,
        
        _postModsLoaded: [],
        _preTickEvent: [],
        _postTickEvent: [],
        _preUpdateRigEvent: [],
        _postUpdateRigEvent: [],
        _preRenderEvent: [],
        _postRenderEvent: [],
        
        subscribePostModsLoaded: function(callback) {
            this._postModsLoaded.push(callback);
        },
        subscribePreTick: function(callback) {
            this._preTickEvent.push(callback);
        },
        subscribePostTick: function(callback) {
            this._postTickEvent.push(callback);
        },
        subscribePreUpdateRig: function(callback) {
            this._preUpdateRigEvent.push(callback);
        },
        subscribePostUpdateRig: function(callback) {
            this._postUpdateRigEvent.push(callback);
        },
        subscribePreRender: function(callback) {
            this._preRenderEvent.push(callback);
        },
        subscribePostRender: function(callback) {
            this._postRenderEvent.push(callback);
        },
        
        raisePostModLoad: function() {
            for (var i = 0; i < this._postModsLoaded.length; i++) {
                this._postModsLoaded[i]();
            }
        },
        raisePreTick: function(goose) {
            for (var i = 0; i < this._preTickEvent.length; i++) {
                this._preTickEvent[i](goose);
            }
        },
        raisePostTick: function(goose) {
            for (var i = 0; i < this._postTickEvent.length; i++) {
                this._postTickEvent[i](goose);
            }
        },
        raisePreUpdateRig: function(goose) {
            for (var i = 0; i < this._preUpdateRigEvent.length; i++) {
                this._preUpdateRigEvent[i](goose);
            }
        },
        raisePostUpdateRig: function(goose) {
            for (var i = 0; i < this._postUpdateRigEvent.length; i++) {
                this._postUpdateRigEvent[i](goose);
            }
        },
        raisePreRender: function(goose, g) {
            for (var i = 0; i < this._preRenderEvent.length; i++) {
                this._preRenderEvent[i](goose, g);
            }
        },
        raisePostRender: function(goose, g) {
            for (var i = 0; i < this._postRenderEvent.length; i++) {
                this._postRenderEvent[i](goose, g);
            }
        }
    },
    
    IMod: {
    },
    
    API: {
        Goose: {
            setSpeed: null,
            setTargetOffscreen: null,
            isGooseAtTarget: null,
            getDistanceToTarget: null,
            setCurrentTaskByID: null,
            chooseRandomTask: null,
            setTaskRoaming: null,
            playHonckSound: null
        },
        Helper: {
            getModDirectory: null
        },
        TaskDatabase: {
            getTaskIndexByID: null,
            getAllLoadedTaskIDs: null,
            getRandomTaskID: null
        }
    },
    
    GooseTaskInfo: function() {
        this.canBePickedRandomly = true;
        this.shortName = "Human-readable name here";
        this.description = "The person who programmed this forgot to give this task a description!";
        this.taskID = "";
    },
    
    GooseRenderData: function() {
        this.DrawingPen = null;
        this.shadowBitmap = null;
        this.shadowBrush = null;
        this.shadowPen = null;
        this.brushGooseWhite = null;
        this.brushGooseOrange = null;
        this.brushGooseOutline = null;
    },
    
    GooseEntity: function(t, ur, r) {
        this.tick = t;
        this.updateRig = ur;
        this.render = r;
        
        this.parameters = {
            WalkSpeed: 80,
            RunSpeed: 200,
            ChargeSpeed: 400,
            AccelerationNormal: 1300,
            AccelerationCharged: 2300,
            StopRadius: -10,
            StepTimeNormal: 0.2,
            StepTimeCharged: 0.1,
            DurationToTrackMud: 15
        };
        
        this.renderData = new GooseShared.GooseRenderData();
        this.position = { x: 300, y: 300 };
        this.velocity = { x: 0, y: 0 };
        this.direction = 90;
        this.targetDirection = { x: 0, y: 0 };
        this.extendingNeck = false;
        this.targetPos = { x: 300, y: 300 };
        this.currentSpeed = 0;
        this.currentAcceleration = 0;
        this.stepInterval = 0;
        this.canDecelerateImmediately = true;
        this.trackMudEndTime = -1;
        this.footMarks = new Array(64);
        this.footMarkIndex = 0;
        this.rig = new GooseShared.Rig();
        this.currentTask = -1;
        this.currentTaskData = null;
        this.taskIndexQueue = [];
    },
    
    SpeedTiers: { Walk: 0, Run: 1, Charge: 2 },
    
    Rig: function() {
        this.feets = new GooseShared.ProceduralFeets();
        this.underbodyCenter = { x: 0, y: 0 };
        this.bodyCenter = { x: 0, y: 0 };
        this.neckLerpPercent = 0;
        this.neckCenter = { x: 0, y: 0 };
        this.neckBase = { x: 0, y: 0 };
        this.neckHeadPoint = { x: 0, y: 0 };
        this.head1EndPoint = { x: 0, y: 0 };
        this.head2EndPoint = { x: 0, y: 0 };
    },
    
    ProceduralFeets: function() {
        this.lFootPos = { x: 0, y: 0 };
        this.rFootPos = { x: 0, y: 0 };
        this.lFootMoveTimeStart = -1;
        this.rFootMoveTimeStart = -1;
        this.lFootMoveOrigin = { x: 0, y: 0 };
        this.rFootMoveOrigin = { x: 0, y: 0 };
        this.lFootMoveDir = { x: 0, y: 0 };
        this.rFootMoveDir = { x: 0, y: 0 };
        this.feetDistanceApart = 6;
    },
    
    ScreenDirection: { Left: 0, Top: 1, Right: 2 },
    
    FootMark: function() {
        this.position = { x: 0, y: 0 };
        this.time = 0;
    }
};

GooseShared.GooseTaskInfo.prototype = {
    getNewTaskData: function(s) { return null; },
    runTask: function(s) {}
};

GooseShared.Rig.UnderBodyRadius = 15;
GooseShared.Rig.UnderBodyLength = 7;
GooseShared.Rig.UnderBodyElevation = 9;
GooseShared.Rig.BodyRadius = 22;
GooseShared.Rig.BodyLength = 11;
GooseShared.Rig.BodyElevation = 14;
GooseShared.Rig.NeccRadius = 13;
GooseShared.Rig.NeccHeight1 = 20;
GooseShared.Rig.NeccExtendForward1 = 3;
GooseShared.Rig.NeccHeight2 = 10;
GooseShared.Rig.NeccExtendForward2 = 16;
GooseShared.Rig.HeadRadius1 = 15;
GooseShared.Rig.HeadLength1 = 3;
GooseShared.Rig.HeadRadius2 = 10;
GooseShared.Rig.HeadLength2 = 5;
GooseShared.Rig.EyeRadius = 2;
GooseShared.Rig.EyeElevation = 3;
GooseShared.Rig.IPD = 5;
GooseShared.Rig.EyesForward = 5;

GooseShared.ProceduralFeets.wantStepAtDistance = 5;
GooseShared.ProceduralFeets.overshootFraction = 0.4;

GooseShared.FootMark.ShrinkTime = 1;
GooseShared.FootMark.Lifetime = 8.5;

var SamEngine = {
    Time: {
        framerate: 120,
        deltaTime: 1 / 120,
        time: 0,
        _startTime: 0,
        
        init: function() {
            this._startTime = Date.now() / 1000;
            this.tickTime();
        },
        
        tickTime: function() {
            this.time = (Date.now() / 1000) - this._startTime;
        }
    },
    
    SamMath: {
        Deg2Rad: Math.PI / 180,
        Rad2Deg: 180 / Math.PI,
        _rand: null,
        
        init: function() {
            this._rand = new java.util.Random();
        },
        
        randomRange: function(min, max) {
            return min + this._rand.nextDouble() * (max - min);
        },
        
        lerp: function(a, b, p) {
            return a * (1 - p) + b * p;
        },
        
        clamp: function(a, min, max) {
            return Math.min(Math.max(a, min), max);
        }
    },
    
    Deck: function(length) {
        this.indices = new Array(length);
        this._i = 0;
        this._reshuffle();
    },
    
    Vector2: function(x, y) {
        this.x = x || 0;
        this.y = y || 0;
    }
};

SamEngine.Vector2.getFromAngleDegrees = function(angle) {
    var rad = angle * SamEngine.SamMath.Deg2Rad;
    return new SamEngine.Vector2(Math.cos(rad), Math.sin(rad));
};

SamEngine.Vector2.distance = function(a, b) {
    var dx = a.x - b.x;
    var dy = a.y - b.y;
    return Math.sqrt(dx * dx + dy * dy);
};

SamEngine.Vector2.lerp = function(a, b, p) {
    return new SamEngine.Vector2(
        SamEngine.SamMath.lerp(a.x, b.x, p),
        SamEngine.SamMath.lerp(a.y, b.y, p)
    );
};

SamEngine.Vector2.dot = function(a, b) {
    return a.x * b.x + a.y * b.y;
};

SamEngine.Vector2.normalize = function(a) {
    if (a.x === 0 && a.y === 0) return new SamEngine.Vector2(0, 0);
    var mag = Math.sqrt(a.x * a.x + a.y * a.y);
    return new SamEngine.Vector2(a.x / mag, a.y / mag);
};

SamEngine.Vector2.magnitude = function(a) {
    return Math.sqrt(a.x * a.x + a.y * a.y);
};

SamEngine.Vector2.clampMagnitude = function(a, maxLen) {
    var mag = SamEngine.Vector2.magnitude(a);
    if (mag > maxLen) {
        return SamEngine.Vector2.normalize(a).mul(maxLen);
    }
    return new SamEngine.Vector2(a.x, a.y);
};

SamEngine.Vector2.add = function(a, b) { return a.add(b); };
SamEngine.Vector2.sub = function(a, b) { return a.sub(b); };
SamEngine.Vector2.mul = function(a, b) {
    if (typeof b === 'number') return a.mul(b);
    return a.mul(b);
};
SamEngine.Vector2.div = function(a, b) { return a.div(b); };

SamEngine.Input = {
    mouseX: 0,
    mouseY: 0,
    leftMouseButton: {
        Held: false,
        Clicked: false,
        Released: false,
        update: function(heldThisFrame) {
            this.Clicked = heldThisFrame && !this.Held;
            this.Released = !heldThisFrame && this.Held;
            this.Held = heldThisFrame;
        }
    }
};

SamEngine.Vector2.zero = new SamEngine.Vector2(0, 0);

SamEngine.Deck.prototype = {
    _reshuffle: function() {
        for (var j = 0; j < this.indices.length; j++) {
            this.indices[j] = j;
            var otherIndex = Math.floor(SamEngine.SamMath.randomRange(0, j + 1));
            var temp = this.indices[j];
            this.indices[j] = this.indices[otherIndex];
            this.indices[otherIndex] = temp;
        }
    },
    
    next: function() {
        var result = this.indices[this._i];
        this._i++;
        if (this._i >= this.indices.length) {
            this._reshuffle();
            this._i = 0;
        }
        return result;
    }
};

SamEngine.Vector2.prototype = {
    add: function(other) {
        return new SamEngine.Vector2(this.x + other.x, this.y + other.y);
    },
    sub: function(other) {
        return new SamEngine.Vector2(this.x - other.x, this.y - other.y);
    },
    neg: function() {
        return new SamEngine.Vector2(-this.x, -this.y);
    },
    mul: function(other) {
        if (typeof other === 'number') {
            return new SamEngine.Vector2(this.x * other, this.y * other);
        }
        return new SamEngine.Vector2(this.x * other.x, this.y * other.y);
    },
    div: function(scalar) {
        return new SamEngine.Vector2(this.x / scalar, this.y / scalar);
    },
    getFromAngleDegrees: function(angle) {
        var rad = angle * SamEngine.SamMath.Deg2Rad;
        return new SamEngine.Vector2(Math.cos(rad), Math.sin(rad));
    },
    distanceTo: function(other) {
        var dx = this.x - other.x;
        var dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    },
    lerpTo: function(other, p) {
        return new SamEngine.Vector2(
            SamEngine.SamMath.lerp(this.x, other.x, p),
            SamEngine.SamMath.lerp(this.y, other.y, p)
        );
    },
    dot: function(other) {
        return this.x * other.x + this.y * other.y;
    },
    normalize: function() {
        if (this.x === 0 && this.y === 0) return new SamEngine.Vector2(0, 0);
        var mag = Math.sqrt(this.x * this.x + this.y * this.y);
        return new SamEngine.Vector2(this.x / mag, this.y / mag);
    },
    magnitude: function() {
        return Math.sqrt(this.x * this.x + this.y * this.y);
    },
    clampMagnitude: function(maxLen) {
        var mag = this.magnitude();
        if (mag > maxLen) {
            return this.normalize().mul(maxLen);
        }
        return new SamEngine.Vector2(this.x, this.y);
    }
};

SamEngine.Time.init();
SamEngine.SamMath.init();