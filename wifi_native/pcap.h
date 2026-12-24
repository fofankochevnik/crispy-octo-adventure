#ifndef WIFI_PCAP_H
#define WIFI_PCAP_H

#include <stdio.h>
#include <stdint.h>
#include <stddef.h>
#include "handshake.h"

/* Write single packet to PCAP file */
int wifi_write_packet(FILE* f, uint8_t* packet, size_t len);

/* Save captured packets to PCAP file */
int wifi_save_handshakes(const char* filename, wifi_handshake_t* hs,
                         uint8_t** packets, size_t pkt_count);

#endif
