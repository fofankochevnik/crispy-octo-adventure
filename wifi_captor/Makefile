# ZTE WiFi Captor CLI Tool
CC := gcc
CFLAGS := -Wall -Wextra -std=c99 -D_ANDROID -fPIC -O2 -I../wifi_native
LDFLAGS := -L../wifi_native -lwifi_native

TARGET := wifi_captor
SRC := main.c

all: $(TARGET)

$(TARGET): $(SRC)
	$(CC) $(CFLAGS) -o $@ $^ $(LDFLAGS)

run: $(TARGET)
	./$(TARGET)

clean:
	rm -f $(TARGET)

install: $(TARGET)
	cp $(TARGET) /data/local/
	cp ../wifi_native/libwifi_native.so /data/local/

.PHONY: all run clean install
