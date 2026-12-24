#ifndef WIFI_WPA_H
#define WIFI_WPA_H

#include <stdint.h>

/* Dictionary attack */
void wifi_dictionary_attack(const char* ssid, const char* password, 
                           const char* pmk_id_hex, int timeout);

/* Check password against PMKID */
int pwd_matches_pmkid(const char* ssid, const char* password, 
                      const char* pmk_id_hex);

/* Derive PTK from PMK and nonces */
void wifi_derive_pmk(const char* ssid, const char* pre_shared_key,
                     const uint8_t* anonce, const uint8_t* snonce,
                     uint8_t* ptk);

/* Parse WPA capabilities from RSN IE */
int wifi_parse_wpa_capabilities(const uint8_t* ie, size_t len);

#endif
