# ─────────────────────────────────────────────────────────────
# Snake — J2ME build for LG KF300 / FreeJ2ME-Plus
# ─────────────────────────────────────────────────────────────

PROJECT   := Tetris
VENDOR    := frostEdson
VERSION   := 1.0.0
PROJECT 	:= Tetris
MIDLET  := com.frost.tetris.TetrisMIDlet

SRC_DIR   := src
RES_DIR   := resources
BUILD_DIR := build
CLASS_DIR := $(BUILD_DIR)/classes
RAW_JAR   := $(BUILD_DIR)/input.jar
OUT_JAR   := $(BUILD_DIR)/$(PROJECT).jar

LIB_DIR   := lib
CLDC      := $(LIB_DIR)/cldcapi11.jar
MIDP      := $(LIB_DIR)/midpapi20.jar
PROGUARD  := $(LIB_DIR)/proguard.jar

EMULATOR_DIR := ../freej2me-plus
EMULATOR_JAR := $(EMULATOR_DIR)/build/freej2me_plus.jar

JAVAC     := /usr/lib/jvm/java-8-openjdk-amd64/bin/javac
JAR       := jar
JAVA      := java

JAVAC_FLAGS := -source 1.3 -target 1.1 \
               -bootclasspath "$(CLDC):$(MIDP)" \
               -Xlint:-options \
               -encoding UTF-8

SOURCES   := $(shell find $(SRC_DIR) -name '*.java')

.PHONY: all jar preverify run clean rebuild check-env

all: jar

# ── 1. Compile all sources together ──────────────────────────
compile:
	@mkdir -p $(CLASS_DIR)
	$(JAVAC) $(JAVAC_FLAGS) -d $(CLASS_DIR) $(SOURCES)

# ── 2. Package raw jar (classes + manifest + resources) ──────
$(RAW_JAR): compile $(RES_DIR)/META-INF/MANIFEST.MF
	@mkdir -p $(CLASS_DIR)
	cp -r $(RES_DIR)/. $(CLASS_DIR)/
	$(JAR) cfm $@ $(RES_DIR)/META-INF/MANIFEST.MF -C $(CLASS_DIR) .

jar: $(OUT_JAR)

# ── 3. Preverify with ProGuard ───────────────────────────────
# ── 3. Preverify with ProGuard ───────────────────────────────
$(OUT_JAR): $(RAW_JAR) $(PROGUARD)
	$(JAVA) -jar $(PROGUARD) \
	  -injars $(RAW_JAR) \
	  -outjars $(OUT_JAR) \
	  -libraryjars $(CLDC) \
	  -libraryjars $(MIDP) \
	  -libraryjars $(JAZZLIB) \
	  -dontshrink -dontoptimize -dontobfuscate \
	  -microedition \
	  -dontwarn \
	  -dontwarn java.util.zip.** \
	  -ignorewarnings \
	  -keep class net.sf.jazzlib.** { *; }
	@echo "==> Built $(OUT_JAR)"

preverify: $(OUT_JAR)

# ── 4. Launch in emulator ────────────────────────────────────
run: $(OUT_JAR) check-env
	@echo "==> Launching $(PROJECT) in FreeJ2ME-Plus (240x320)"
	cd $(EMULATOR_DIR) && \
	  $(JAVA) -jar build/freej2me_plus.jar \
	    "file://$(abspath $(OUT_JAR))" 0 240 320

check-env:
	@test -f $(EMULATOR_JAR) || \
	  (echo "Emulator jar missing: $(EMULATOR_JAR)"; \
	   echo "Build it: cd $(EMULATOR_DIR) && ant"; exit 1)

# ── 5. Housekeeping ──────────────────────────────────────────
clean:
	rm -rf $(BUILD_DIR)

rebuild: clean all

# Print resolved variables (useful when debugging paths)
print-%:
	@echo '$* = $($*)'
