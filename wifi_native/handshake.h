#ifndef WIFI_HANDSHAKE_H
#define WIFI_HANDSHAKE_H

#include <stdint.h>
#include <stddef.h>

/* Handshake states */
typedef enum {
    HS_STATE_NONE,
    HS_STATE_DEAUTH_SENT,
    HS_STATE_PACKET_1,  // Supplicant -> Authenticator
    HS_STATE_PACKET_2,  // Authenticator -> Supplicant (ANonce)
    HS_STATE_PACKET_3,  // Supplicant -> Authenticator (SNonce)
    HS_STATE_PACKET_4,  // Authenticator -> Supplicant (GTK)
    HS_STATE_COMPLETE
} wifi_handshake_state_t;

typedef struct {
    uint8_t ssid[33];
    uint8_t ssid_len;
    int found;
} wifi_ssid_info_t;

typedef struct {
    int is_wpa2;
    int has_pmf;
    int cipher_group;
    uint8_t cipher_types[2];
    int found;
    int pmf_status;
} wifi_rsn_info_t;

typedef struct {
    uint16_t magic;
    wifi_handshake_state_t state;
    char auth_algorithm[32];
    uint8_t anonce[32];
    uint8_t snonce[32];
    uint8_t *ssid;
    wifi_ssid_info_t ssid_info;
    wifi_rsn_info_t rsn_info;
    uint8_t *pmk;
    uint8_t *key;
    int pmk_len;
    int key_len;
    int mic_validated;
    int key_verified;
} wifi_handshake_t;

/* Handshake constants */
#define HANDSHAKE_MAGIC 0x4857 (uint16_t)  /* HW */

/* Functions */
wifi_handshake_t* wifi_handshake_create(void);
void wifi_handshake_free(wifi_handshake_t* hs);
wifi_rsn_info_t* wifi_parse_rsn_ie(const uint8_t* frame, size_t len);
int wifi_parse_handshake_packets(uint8_t** packets, size_t pkt_count,
                                  uint8_t* hs_data, size_t* out_len);
void wifi_parse_supplicant_info(const uint8_t* hs_data, size_t len,
                                wifi_ssid_info_t* ssid);
int wifi_validate_handshake_sequence(wifi_handshake_t* hs);

#endif
