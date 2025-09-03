# Simple wrapper Makefile that delegates to Maven
.PHONY: all build package clean install

# Change this if your server folder is elsewhere:
PLUGINS_DIR ?= ../server/plugins

all: package

build:
	mvn -B -DskipTests compile

package:
	mvn -B -DskipTests package

install: package
	@mkdir -p "$(PLUGINS_DIR)"
	@jarfile=$$(ls -1 target/*.jar | head -n1); \
	echo "Copying $$jarfile -> $(PLUGINS_DIR)/"; \
	cp "$$jarfile" "$(PLUGINS_DIR)/"

clean:
	mvn -B clean
