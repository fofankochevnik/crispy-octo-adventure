#ifndef WIFI_MONITOR_H
#define WIFI_MONITOR_H

#include <stdint.h>

/* Enable monitor mode on MediaTek device */
int wifi_enable_monitor(const char* iface, int channel, int width_mhz);

/* Enable radiotap interface */
int wifi_enable_radiotap(const char* iface);

/* Set channel for roaming */
int wifi_set_channel(const char* iface, int channel);

/* Switch to STA mode */
int wifi_disable_monitor(const char* iface, int channel, int width_mhz);

/* Open radiotap for reading packets */
int wifi_open_radiotap(const char* iface, struct pcap_file_header* pcap);

#endif
