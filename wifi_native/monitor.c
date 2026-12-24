/*
 * ZTE WiFi Hacker - Monitor Mode Handler
 * Управление monitor mode через MediaTek priv cmd
 */

#include <stdio.h>
#include <string.h>
#include <unistd.h>
#include <fcntl.h>
#include <sys/ioctl.h>
#include <linux/if.h>
#include <linux/if_packet.h>
#include <netinet/in.h>
#include "monitor.h"

#define SIOCDEVPRIVATE 0x89F1
#define MTK_MONITOR_CMD (SIOCDEVPRIVATE + 1)
#define MONITOR_CMD_SIZE 512

/* MediaTek Monitor Command Format */
struct mtk_monitor_cmd {
    char command[520];
    int used_len;
    int total_len;
};

/* Convert SSID to bytes */
void ssid_to_bytes(const char* ssid, uint8_t* out, size_t out_len) {
    size_t ssid_len = strlen(ssid);
    if (ssid_len >= out_len) {
        ssid_len = out_len - 1;
    }
    
    out[0] = ssid_len;
    memcpy(out + 1, ssid, ssid_len);
}

/* Enable Monitor Mode */
int wifi_enable_monitor(const char* iface, int channel, int width_mhz) {
    int fd = socket(AF_INET, SOCK_DGRAM, 0);
    if (fd < 0) {
        perror("socket");
        return -1;
    }
    
    struct mtk_monitor_cmd cmd;
    memset(&cmd, 0, sizeof(cmd));
    
    /* Build command: "MONITOR 1 <channel> <width_mhz> 0" */
    snprintf(cmd.command, MONITOR_CMD_SIZE, 
             "MONITOR 1 %d %d 0", channel, width_mhz);
    
    cmd.used_len = strlen(cmd.command);
    cmd.total_len = cmd.used_len;
    
    if (write(fd, &cmd, sizeof(cmd)) < 0) {
        perror("write monitor cmd");
        close(fd);
        return -1;
    }
    
    close(fd);
    return 0;
}

/* Enable Radiotap Interface */
int wifi_enable_radiotap(const char* iface) {
    int fd = socket(AF_PACKET, SOCK_RAW, htons(ETH_P_ALL));
    if (fd < 0) {
        perror("socket radiotap");
        return -1;
    }
    
    struct ifreq ifr;
    memset(&ifr, 0, sizeof(ifr));
    
    /* Set up interface */
    strncpy(ifr.ifr_name, iface, IFNAMSIZ - 1);
    ifr.ifr_flags = IFF_UP | IFF_PROMISC;
    
    if (ioctl(fd, SIOCSIFFLAGS, &ifr) < 0) {
        perror("set radiotap flags");
        close(fd);
        return -1;
    }
    
    close(fd);
    return 0;
}

/* Set channel for radiotap (remain-on-channel) */
int wifi_set_channel(const char* iface, int channel) {
    int fd = socket(AF_NETLINK, SOCK_RAW, NETLINK_GENERIC);
    if (fd < 0) {
        perror("netlink socket");
        return -1;
    }
    
    /* Send remain-on-channel command via nl80211 */
    struct nlmsghdr *nlh;
    void *msg;
    
    /* This would be implemented with libnl-genl or raw Netlink */
    close(fd);
    
    return 0;
}

/* Switch to STA mode (disable monitor) */
int wifi_disable_monitor(const char* iface, int channel, int width_mhz) {
    int fd = socket(AF_INET, SOCK_DGRAM, 0);
    if (fd < 0) {
        perror("socket");
        return -1;
    }
    
    struct mtk_monitor_cmd cmd;
    memset(&cmd, 0, sizeof(cmd));
    
    snprintf(cmd.command, MONITOR_CMD_SIZE,
             "MONITOR 0 %d %d 0", channel, width_mhz);
    
    cmd.used_len = strlen(cmd.command);
    cmd.total_len = cmd.used_len;
    
    if (write(fd, &cmd, sizeof(cmd)) < 0) {
        perror("write disable cmd");
        close(fd);
        return -1;
    }
    
    close(fd);
    return 0;
}

/* Open radiotap interface for reading */
int wifi_open_radiotap(const char* iface, struct pcap_file_header* pcap) {
    int fd = socket(AF_PACKET, SOCK_RAW, htons(ETH_P_ALL));
    if (fd < 0) {
        perror("open radiotap");
        return -1;
    }
    
    return fd;  /* Return file descriptor for reading */
}
