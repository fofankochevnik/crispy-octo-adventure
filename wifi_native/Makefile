# Makefile for ZTE WiFi Native Library

CC := gcc
CFLAGS := -Wall -Wextra -std=c99 -DANDROID -fPIC -O2
LDFLAGS := -shared

SRCS := \
	handshake.c \
	monitor.c \
	inject.c \
	wpa.c \
	pcap.c

TARGET := libwifi_native.so

all: $(TARGET)

$(TARGET): $(SRCS)
	$(CC) $(CFLAGS) $(LDFLAGS) -o $@ $^

clean:
	rm -f $(TARGET)

.PHONY: all clean
