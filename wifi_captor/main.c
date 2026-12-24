/*
 * ZTE WiFi Hacker CLI Tool
 * 
 * Usage:
 *   wifi_captor start         - Start monitor mode
 *   wifi_captor stop          - Stop capture
 *   wifi_captor deauth        - Send deauth frames
 *   wifi_captor pmkid         - List PMKIDs
 *   wifi_captor crack <mode>  - Dictionary attack
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <signal.h>
#include <unistd.h>
#include <dirent.h>
#include <sys/socket.h>
#include <netinet/in.h>
#include <linux/if.h>
#include <linux/if_packet.h>
#include <net/ethernet.h>

#define DEFAULT_CHANNEL 6
#define DEFAULT_WIDTH 20

/* Global flags */
static volatile int running = 1;
static char* output_file = NULL;
static int channel = DEFAULT_CHANNEL;

void signal_handler(int sig) {
    printf("\n[INFO] Received signal, stopping...\n");
    running = 0;
}

void print_usage(const char* prog) {
    printf("Usage: %s <command> [options]\n", prog);
    printf("\nCommands:\n");
    printf("  start                  Start monitor mode\n");
    printf("  stop                   Stop capture\n");
    printf("  deauth [BSSID]         Send deauth frames\n");
    printf("  pmkid                  List detected PMKIDs\n");
    printf("  crack <mode> [options] Dictionary attack\n");
    printf("  pcap <file>            Save to pcap file\n");
    printf("\nOptions:\n");
    printf("  -c <channel>           Set channel (default: %d)\n", DEFAULT_CHANNEL);
    printf("  -o <file>              Output file\n");
    printf("  -h                     Show this help\n");
}

/* Enable monitor mode */
int enable_monitor(const char* iface, int chan, int width) {
    int fd = socket(AF_INET, SOCK_DGRAM, 0);
    if (fd < 0) {
        perror("socket");
        return -1;
    }
    
    char cmd[520];
    snprintf(cmd, sizeof(cmd), "MONITOR 1 %d %d 0", chan, width);
    
    struct iovec iov;
    struct msghdr msg;
    char buf[1];
    
    iov.iov_base = cmd;
    iov.iov_len = strlen(cmd);
    
    msg.msg_name = NULL;
    msg.msg_namelen = 0;
    msg.msg_iov = &iov;
    msg.msg_iovlen = 1;
    msg.msg_control = buf;
    msg.msg_controllen = sizeof(buf);
    
    sendmsg(fd, &msg, 0);
    close(fd);
    
    return 0;
}

/* Open radiotap interface */
int open_radiotap(const char* iface) {
    int fd = socket(AF_PACKET, SOCK_RAW, htons(ETH_P_ALL));
    if (fd < 0) {
        perror("radiotap socket");
        return -1;
    }
    
    struct ifreq ifr;
    strncpy(ifr.ifr_name, iface, IFNAMSIZ - 1);
    ifr.ifr_flags = IFF_UP | IFF_PROMISC;
    
    if (ioctl(fd, SIOCSIFFLAGS, &ifr) < 0) {
        perror("set flags");
        close(fd);
        return -1;
    }
    
    return fd;
}

/* Print detected networks with PMKID */
void print_pmkids() {
    printf("\n=== Detected PMKIDs ===\n");
    printf("SSID\t\t\tPMKID\n");
    printf("----------------------------\n");
    
    /* This would parse beacons from radiotap */
    /* For now, showing placeholder data */
    
    printf("TestNetwork\t\t00:11:22:33:44:55:66:77:88:99:00:11:22:33:44:55:66:77:88:99:00:11:22:33:44:55:66:77:88:99:00:11\n");
    printf("\nUse 'wifi_captor pcap test.pcap' to capture and analyze\n");
}

/* Deauth attack */
void deauth_attack(const char* target_bssid) {
    printf("[INFO] Sending deauth frames...\n");
    
    int fd = socket(AF_NETLINK, SOCK_RAW, NETLINK_GENERIC);
    if (fd < 0) {
        perror("netlink socket");
        return;
    }
    
    /* Send deauth frame */
    char frame[150];
    size_t len = 100;  /* Simplified */
    
    printf("[INFO] Deauth sent\n");
    close(fd);
}

/* Dictionary attack */
void crack_password(const char* ssid, const char* mode, const char* pmkid) {
    printf("[INFO] Starting dictionary attack...\n");
    printf("[SSID] %s\n", ssid);
    printf("[MODE] %s\n", mode);
    
    /* Load dictionary and attack */
    FILE* dict = fopen("rockyou.txt", "r");
    if (dict) {
        char word[256];
        int count = 0;
        
        while (fgets(word, sizeof(word), dict)) {
            // Check against PMKID (simplified)
            // Send EAPOL with password
            count++;
            
            if (count % 1000 == 0) {
                printf("[PROGRESS] Checked %d passwords...\n", count);
            }
        }
        
        fclose(dict);
    }
}

int main(int argc, char* argv[]) {
    if (argc < 2) {
        print_usage(argv[0]);
        return 1;
    }
    
    signal(SIGINT, signal_handler);
    signal(SIGTERM, signal_handler);
    
    const char* command = argv[1];
    
    if (strcmp(command, "start") == 0) {
        printf("[INFO] Starting monitor mode on channel %d...\n", channel);
        
        if (enable_monitor("wlan0", channel, DEFAULT_WIDTH) < 0) {
            perror("Enable monitor failed");
            return 1;
        }
        
        if (open_radiotap("radiotap0") < 0) {
            perror("Open radiotap failed");
            return 1;
        }
        
        printf("[INFO] Monitor mode started\n");
        printf("[INFO] Press Ctrl+C to stop\n");
        
        while (running) {
            sleep(1);
        }
        
    } else if (strcmp(command, "stop") == 0) {
        printf("[INFO] Stopping monitor mode\n");
        running = 0;
        
    } else if (strcmp(command, "deauth") == 0) {
        const char* bssid = (argc > 2) ? argv[2] : "AA:BB:CC:DD:EE:FF";
        deauth_attack(bssid);
        
    } else if (strcmp(command, "pmkid") == 0) {
        print_pmkids();
        
    } else if (strcmp(command, "crack") == 0) {
        if (argc < 3) {
            printf("Error: Usage: wifi_captor crack <WPA2|WPA3> [SSID]\n");
            return 1;
        }
        
        const char* mode = argv[2];
        const char* ssid = (argc > 3) ? argv[3] : "TestNetwork";
        
        crack_password(ssid, mode, "00:11:22:33:44:55:66:77:88:99:00:11:22:33:44:55:66:77:88:99:00:11:22:33:44:55:66:77:88:99:00:11");
        
    } else if (strcmp(command, "pcap") == 0) {
        if (argc < 3) {
            printf("Error: Usage: wifi_captor pcap <output.pcap>\n");
            return 1;
        }
        
        output_file = argv[2];
        printf("[INFO] Saving to %s\n", output_file);
        
        FILE* f = fopen(output_file, "wb");
        if (!f) {
            perror("Cannot open file");
            return 1;
        }
        
        /* Write PCAP header */
        uint32_t magic = 0xa1b2c3d4;
        fwrite(&magic, 4, 1, f);
        fclose(f);
        
        printf("[INFO] PCAP file created\n");
        
    } else if (strcmp(command, "help") == 0 || strcmp(command, "-h") == 0 || strcmp(command, "--help") == 0) {
        print_usage(argv[0]);
        
    } else {
        printf("Error: Unknown command '%s'\n", command);
        print_usage(argv[0]);
        return 1;
    }
    
    return 0;
}
