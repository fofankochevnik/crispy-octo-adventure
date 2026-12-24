/*
 * ZTE WiFi Hacker - PCAP Writer
 */

#include <stdio.h>
#include <string.h>
#include "pcap.h"

/* Write single packet to PCAP file */
int wifi_write_packet(FILE* f, uint8_t* packet, size_t len) {
    /* PCAP header: ts_sec, ts_usec, caplen, len */
    uint32_t ts_sec = time(NULL);
    uint32_t ts_usec = 0;
    uint32_t caplen = len;
    uint32_t pktlen = len;
    
    uint8_t header[16];
    memcpy(header, &ts_sec, 4);
    memcpy(header + 4, &ts_usec, 4);
    memcpy(header + 8, &caplen, 4);
    memcpy(header + 12, &pktlen, 4);
    
    fwrite(header, 1, 16, f);
    return fwrite(packet, 1, len, f);
}

/* Save captured handshakes to pcap file */
int wifi_save_handshakes(const char* filename, wifi_handshake_t* hs,
                         uint8_t** packets, size_t pkt_count) {
    FILE* f = fopen(filename, "wb");
    if (!f) {
        perror("Cannot open file");
        return -1;
    }
    
    /* Write PCAP global header */
    uint32_t magic = 0xa1b2c3d4;
    uint16_t version_major = 2;
    uint16_t version_minor = 4;
    int32_t thiszone = 0;
    uint32_t sigfigs = 0;
    uint32_t snaplen = 65535;
    uint32_t linktype = 127;  /* LINKTYPE_IEEE802_11_RADIOTAP */
    
    fwrite(&magic, 4, 1, f);
    fwrite(&version_major, 2, 1, f);
    fwrite(&version_minor, 2, 1, f);
    fwrite(&thiszone, 4, 1, f);
    fwrite(&sigfigs, 4, 1, f);
    fwrite(&snaplen, 4, 1, f);
    fwrite(&linktype, 4, 1, f);
    
    /* Write packets */
    for (size_t i = 0; i < pkt_count; i++) {
        if (wifi_write_packet(f, packets[i], strlen((char*)packets[i])) > 0) {
            wifi_write_packet(f, packets[i], strlen((char*)packets[i]));
        }
    }
    
    fclose(f);
    return 0;
}
