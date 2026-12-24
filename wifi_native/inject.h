#ifndef WIFI_INJECT_H
#define WIFI_INJECT_H

#include <stdint.h>

/* Send Probe Request frame */
int wifi_send_probe_request(const char* iface, const char* ssid, 
                            int channel, uint8_t* bssid);

/* Send Deauth frame */
int wifi_send_deauth(const char* iface, uint8_t* target_bssid, 
                     uint8_t* src_bssid);

/* Build Probe Request frame (returns frame length) */
size_t build_probe_request(uint8_t* frame, const char* ssid, 
                           int channel, uint8_t* bssid);

/* Build Deauth frame (returns frame length) */
size_t build_deauth_frame(uint8_t* frame, uint8_t* target_bssid,
                          uint8_t* src_bssid);

#endif
