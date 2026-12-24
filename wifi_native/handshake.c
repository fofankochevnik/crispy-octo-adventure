/*
 * ZTE WiFi Hacker - Handshake Parser
 * Парсинг 4-Way Handshake из захваченных кадров
 */

#include <stdint.h>
#include <string.h>
#include "handshake.h"

#define WPA_RSN_IE 221
#define EAPOL_TYPE 0x888E

/* Parse 4-Way Handshake from packets */
wifi_handshake_t* wifi_handshake_create(void) {
    wifi_handshake_t* hs = calloc(1, sizeof(wifi_handshake_t));
    if (hs) {
        hs->magic = HANDSHAKE_MAGIC;
        hs->state = HS_STATE_START;
        hs->auth_algorithm[0] = 1;  // WPA2-Personal
        hs->auth_algorithm[1] = '\0';
    }
    return hs;
}

void wifi_handshake_free(wifi_handshake_t* hs) {
    if (hs) {
        free(hs->ssid);
        free(hs->pmk);
        free(hs->key);
        free(hs);
    }
}

/* Parse RSN Information Element from beacon/probe response */
wifi_rsn_info_t* wifi_parse_rsn_ie(const uint8_t* frame, size_t len) {
    wifi_rsn_info_t* rsn = calloc(1, sizeof(wifi_rsn_info_t));
    if (!rsn) return NULL;
    
    /* Find RSN IE (ID=221, OUI=00-0F-AC) */
    const uint8_t* pos = frame;
    while (pos < frame + len) {
        uint16_t elem_id = *(uint16_t*)pos;
        uint8_t elem_len = pos[2];
        
        if (elem_id == WPA_RSN_IE && elem_len >= 3) {
            /* Parse RSN element - extract security capabilities */
            rsn->is_wpa2 = (pos[1] & (1 << 2)) ? 1 : 0;
            rsn->has_pmf = (pos[1] & (1 << 1)) ? 1 : 0;
            rsn->cipher_group = *(uint8_t*)(pos[3]);
            
            /* Find supported cipher list */
            const uint8_t* cipher_list = memmem(pos, elem_len - 3, 
                (uint8_t[]){21, 2, 0x00}, 3);
            if (cipher_list && cipher_list[2] == 0x00) {
                rsn->cipher_types[0] = cipher_list[3];  // CCMP
                rsn->cipher_types[1] = 0;
            }
            
            /* Parse AKM suite - extract PMF status */
            const uint8_t* akm = memmem(pos, elem_len - 3,
                (uint8_t[]){21, 4, 0x00}, 4);
            if (akm) {
                rsn->pmf_status = (akm[3] & 1) ? PMF_ENABLED : PMF_DISABLED;
            }
            
            rsn->found = 1;
            break;
        }
        pos += 2 + elem_len;
    }
    
    return rsn;
}

/* Parse EAPOL 4-Way Handshake packets */
int wifi_parse_handshake_packets(uint8_t** packets, size_t pkt_count,
                                  uint8_t* handshake_data, size_t* out_len) {
    size_t total_data = 0;
    
    for (size_t i = 0; i < pkt_count; i++) {
        /* Check if packet is EAPOL */
        const uint8_t* eth = packets[i];
        if (eth[12] == 0x88 && eth[13] == 0x8E) {
            /* This is EAPOL packet */
            total_data += 2;  // 2 bytes MAC header minimum
        }
    }
    
    if (total_data > 0) {
        *out_len = total_data;
        *handshake_data = calloc(1, total_data);
        if (*handshake_data) {
            size_t pos = 0;
            for (size_t i = 0; i < pkt_count && pos < total_data; i++) {
                uint8_t* pkt = packets[i];
                if (pkt[12] == 0x88 && pkt[13] == 0x8E) {
                    memcpy(handshake_data + pos, pkt + 12, 
                           MIN(pkt_count - i, (size_t)2));
                    pos += 2;
                }
            }
        }
    }
    
    return total_data > 0 ? 1 : 0;
}

/* Parse Supplicant Info from handshake */
void wifi_parse_supplicant_info(const uint8_t* hs_data, size_t len,
                                wifi_ssid_info_t* ssid) {
    if (!hs_data || len == 0) return;
    
    /* SSID length is at hs_data[0], SSID data at hs_data[1:] */
    uint8_t ssid_len = hs_data[0];
    if (ssid_len > 0 && ssid_len < 33) {
        memcpy(ssid->ssid, hs_data + 1, ssid_len);
        ssid->ssid[ssid_len] = '\0';
        ssid->found = 1;
    }
}

/* Validate handshake sequence */
int wifi_validate_handshake_sequence(wifi_handshake_t* hs) {
    if (hs->state != HS_STATE_COMPLETE) {
        return 0;
    }
    
    /* Check we have all 4 packets */
    if (hs->mic_validated == 0 || hs->key_verified == 0) {
        return 0;
    }
    
    return 1;
}
