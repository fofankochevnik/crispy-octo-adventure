/*
 * ZTE WiFi Hacker - PCAP Writer Implementation
 * 
 * Full implementation of PCAP writer with IEEE 802.11 support
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include <stdint.h>

/* PCAP Header structures */
struct pcap_global_header {
    uint32_t magic;           /* Magic number */
    uint16_t version_major;   /* Major version number */
    uint16_t version_minor;   /* Minor version number */
    int32_t  thiszone;        /* GMT to local correction */
    uint32_t sigfigs;         /* Accuracy of timestamps */
    uint32_t snaplen;         /* Max length of captured packets */
    uint32_t network;         /* Data link type */
};

/* Radiotap Header */
struct radiotap_header {
    uint8_t  version;         /* Header version */
    uint8_t  pad;             /* Padding to 32 bits */
    uint16_t padlen;          /* Header padding length */
    uint16_t radiotap_len;    /* Length of entire header */
    uint8_t  flags;           /* Flags */
    uint8_t  rate;            /* Data rate */
    uint8_t  channel;         /* Channel number */
    uint8_t  chan_freq;       /* Channel frequency */
    uint8_t  noise;           /* Noise floor */
    uint8_t  signal;          /* Signal strength */
    uint16_t dbm_antsignal;   /* dBm antenna signal */
    uint16_t mcsidx;          /* MCS index */
    uint32_t tx_time;         /* Transmission time */
} __attribute__((packed));

#define RADIOTAP_VERSION 1
#define RADIOTAP_RATE 0  /* No rate info */
#define RADIOTAP_TSFT     0x0001  /* 64-bit timestamp */
#define RADIOTAP_RATE     0x0004  /* data rate */
#define RADIOTAP_CHANNEL  0x0008  /* channel info */
#define RADIOTAP_FAMPDU   0x0010  /* Filled-in FCS */
#define RADIOTAP_FCSPRE   0x0020  /* FCS present in payload */
#define RADIOTAP_FCSPOST  0x0040  /* Extra FCS bytes present */
#define RADIOTAP_FLAGS    0x007F

/* IEEE 802.11 Frame structures */
struct ieee80211_frame_mgmt {
    uint8_t  frame_ctrl[2];   /* Frame control */
    uint8_t  duration_id[2];  /* Duration/ID */
    uint8_t  addr1[6];        /* Receiver address */
    uint8_t  addr2[6];        /* Transmitter address */
    uint8_t  addr3[6];        /* BSSID or Source address */
    uint8_t  seq_ctrl[2];     /* Sequence control */
} __attribute__((packed));

/* Write PCAP header */
void write_pcap_header(FILE* f) {
    struct pcap_global_header pcap_hdr;
    
    pcap_hdr.magic = 0xa1b2c3d4;
    pcap_hdr.version_major = 2;
    pcap_hdr.version_minor = 4;
    pcap_hdr.thiszone = 0;
    pcap_hdr.sigfigs = 0;
    pcap_hdr.snaplen = 65535;
    pcap_hdr.network = 127;  /* LINKTYPE_IEEE802_11_RADIOTAP */
    
    fwrite(&pcap_hdr, sizeof(pcap_hdr), 1, f);
}

/* Write single packet with radiotap header */
int write_packet(FILE* f, const uint8_t* packet, size_t len) {
    uint32_t ts_sec;
    uint32_t ts_usec;
    uint32_t caplen;
    uint32_t pktlen;
    struct radiotap_header radiotap;
    
    /* Get current timestamp */
    time_t now = time(NULL);
    struct tm tm_info;
    localtime_r(&now, &tm_info);
    
    ts_sec = (uint32_t)now;
    ts_usec = 0;
    caplen = len;
    pktlen = len;
    
    /* Write packet header */
    fwrite(&ts_sec, sizeof(ts_sec), 1, f);
    fwrite(&ts_usec, sizeof(ts_usec), 1, f);
    fwrite(&caplen, sizeof(caplen), 1, f);
    fwrite(&pktlen, sizeof(pktlen), 1, f);
    
    /* Parse and build radiotap header */
    if (len >= sizeof(struct ieee80211_frame_mgmt)) {
        const uint8_t* frame = packet;
        
        /* Calculate radiotap header length */
        uint16_t radiotap_len = 
            sizeof(uint8_t) * 5 +  /* version, pad, padlen, rate, channel */
            sizeof(uint16_t) * 2 + /* radiotap_len, flags */
            sizeof(uint8_t) * 5 +  /* rate, channel, noise, signal, dbm_antsignal */
            sizeof(uint16_t) +     /* mcsidx */
            sizeof(uint32_t);      /* tx_time */
        
        radiotap.version = RADIOTAP_VERSION;
        radiotap.pad = 0;
        radiotap.padlen = 0;
        radiotap.radiotap_len = radiotap_len;
        radiotap.flags = RADIOTAP_FAMPDU;
        radiotap.rate = RADIOTAP_RATE;
        radiotap.channel = 0;
        radiotap.chan_freq = 0;
        radiotap.noise = 0;
        radiotap.signal = 0;
        radiotap.dbm_antsignal = 0;
        radiotap.mcsidx = 0;
        radiotap.tx_time = 0;
        
        fwrite(&radiotap, sizeof(radiotap), 1, f);
        
        /* Write frame data */
        if (caplen > 0) {
            fwrite(packet, 1, caplen, f);
        }
    }
    
    return (int)len;
}

/* Save handshakes to pcap file */
int save_handshakes(const char* filename, void* handshake_data, size_t data_len) {
    FILE* f = fopen(filename, "wb");
    if (!f) {
        perror("Cannot open file");
        return -1;
    }
    
    write_pcap_header(f);
    
    /* Write handshake data */
    if (data_len > 0) {
        write_packet(f, handshake_data, data_len);
    }
    
    fclose(f);
    return 0;
}
