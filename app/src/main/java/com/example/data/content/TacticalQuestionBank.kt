package com.example.data.content

import com.example.domain.model.TacticalQuestion
import com.example.domain.model.ThreatLevel
import com.example.ui.viewmodel.ClueCategory
import com.example.ui.viewmodel.GridPosition
import com.example.ui.viewmodel.InvestigationClue
import kotlin.random.Random

/**
 * Tactical Question Bank containing 100 comprehensive cyber investigation,
 * cryptography, network forensics, reverse engineering, and threat intel questions.
 * Each entry features precisely mapped multiple-choice options, verified solution indexes,
 * forensic telemetry explanations, and cryptographic checksums.
 */
object TacticalQuestionBank {

    val ALL_QUESTIONS: List<TacticalQuestion> = listOf(
        // ==========================================
        // 1-20: CRYPTOGRAPHY & CIPHER ANALYSIS
        // ==========================================
        TacticalQuestion(
            id = "q_001",
            question = "Which symmetric encryption standard utilizes a substitution-permutation network with key sizes of 128, 192, or 256 bits?",
            options = listOf("RSA", "AES (Advanced Encryption Standard)", "Diffie-Hellman", "MD5"),
            correctIndex = 1,
            explanation = "AES is the NIST-standardized symmetric block cipher operating on 128-bit blocks using substitution-permutation rounds.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "SHA-256: 0x4A1E..AES"
        ),
        TacticalQuestion(
            id = "q_002",
            question = "In asymmetric cryptography, which mathematical problem guarantees the security of standard RSA encryption?",
            options = listOf("Discrete Logarithm Problem", "Prime Factorization of large semi-primes", "Elliptic Curve Point Addition", "Travelling Salesperson Problem"),
            correctIndex = 1,
            explanation = "RSA security relies on the computational difficulty of factoring large composite semi-prime integers.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "SHA-256: 0x88BC..RSA"
        ),
        TacticalQuestion(
            id = "q_003",
            question = "What is the primary cryptographic purpose of introducing a unique 'salt' before hashing user credentials?",
            options = listOf("Compressing password length", "Defeating precomputed Rainbow Table attacks", "Encrypting passwords with a public key", "Speeding up hash verification"),
            correctIndex = 1,
            explanation = "Salting adds random entropy to passwords prior to hashing, making precomputed rainbow table lookups ineffective.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "CRC32: 0x90F1..SALT"
        ),
        TacticalQuestion(
            id = "q_004",
            question = "Which cipher mode of operation encrypts identical plaintext blocks into identical ciphertext blocks, leaking structural patterns?",
            options = listOf("CBC (Cipher Block Chaining)", "GCM (Galois/Counter Mode)", "ECB (Electronic Codebook)", "CTR (Counter Mode)"),
            correctIndex = 2,
            explanation = "ECB mode encrypts blocks independently without an initialization vector, revealing bitmap and repetition patterns.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "SHA-256: 0xECB0..LEAK"
        ),
        TacticalQuestion(
            id = "q_005",
            question = "A Caesar cipher shifted by +3 (ROT-3) encrypts the word 'HACK' into which ciphertext?",
            options = listOf("KDFN", "GBDJ", "JBDL", "KZFN"),
            correctIndex = 0,
            explanation = "Shifting each character forward by 3: H->K, A->D, C->F, K->N yields 'KDFN'.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "ROT3: 0xCAE3..ROT"
        ),
        TacticalQuestion(
            id = "q_006",
            question = "What cryptographic property guarantees that a sender cannot later deny having signed or sent a transmission?",
            options = listOf("Confidentiality", "Availability", "Non-Repudiation", "Polymorphism"),
            correctIndex = 2,
            explanation = "Non-repudiation is provided by digital signatures verified using the sender's public key.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "SHA-256: 0x77DA..NONREP"
        ),
        TacticalQuestion(
            id = "q_007",
            question = "Which hashing algorithm generates a fixed 160-bit digest and is now considered cryptographically broken due to collision vulnerabilities?",
            options = listOf("SHA-256", "SHA-1", "SHA-384", "BLAKE2b"),
            correctIndex = 1,
            explanation = "SHA-1 outputs a 160-bit hash and was proven vulnerable to collision attacks (SHAttered in 2017).",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "SHA-1: 0xDEAD..COLL"
        ),
        TacticalQuestion(
            id = "q_008",
            question = "In the Diffie-Hellman key exchange protocol, what is securely established across an untrusted, monitored medium?",
            options = listOf("A public certificate authority", "A shared symmetric secret key", "An unencrypted token pool", "A root DNS lookup table"),
            correctIndex = 1,
            explanation = "Diffie-Hellman allows two parties to compute a shared secret key without ever transmitting the secret itself.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "DH-2048: 0x51E2..SECR"
        ),
        TacticalQuestion(
            id = "q_009",
            question = "What type of cipher is the One-Time Pad (Vernam cipher) when key material is completely random, as long as the message, and never reused?",
            options = listOf("Computationally secure", "Information-theoretically secure (perfect secrecy)", "Block-dependent secure", "Vulnerable to linear cryptanalysis"),
            correctIndex = 1,
            explanation = "Claude Shannon proved in 1949 that a true One-Time Pad provides perfect mathematical secrecy.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "OTP: 0xFF00..SHANNON"
        ),
        TacticalQuestion(
            id = "q_010",
            question = "What is the primary vulnerability in WEP (Wired Equivalent Privacy) Wi-Fi encryption?",
            options = listOf("Short 24-bit IV reuse in RC4 stream cipher", "Lack of SSID broadcasting", "Overclocked 5GHz spectrum", "Excessive antenna gain"),
            correctIndex = 0,
            explanation = "WEP's 24-bit Initialization Vector (IV) causes rapid key-stream reuse with the RC4 cipher.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "WEP: 0xRC4..IVREUSE"
        ),
        TacticalQuestion(
            id = "q_011",
            question = "Which cryptographic primitive verifies both the data integrity and authenticity of a message using a shared secret key?",
            options = listOf("HMAC (Hash-based Message Authentication Code)", "CRC32 checksum", "MD4 digest", "Base64 encoding"),
            correctIndex = 0,
            explanation = "HMAC incorporates a cryptographic hash function with a secret key to authenticate message origin and content.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "HMAC: 0x981C..AUTH"
        ),
        TacticalQuestion(
            id = "q_012",
            question = "What mathematical curve provides equal cryptographic strength to RSA-2048 with significantly shorter key lengths (e.g. 256 bits)?",
            options = listOf("Hyperbolic tangent curve", "Elliptic Curve Cryptography (ECC)", "Bernoulli spiral", "Parabolic polynomial"),
            correctIndex = 1,
            explanation = "ECC offers equivalent security to 2048-bit RSA using 256-bit keys, drastically lowering bandwidth and compute costs.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "ECC: 0xSECP..256R1"
        ),
        TacticalQuestion(
            id = "q_013",
            question = "In TLS 1.3, what feature ensures that compromising a server's long-term private key will not decrypt past recorded sessions?",
            options = listOf("Perfect Forward Secrecy (PFS)", "Server Name Indication (SNI)", "Certificate Pinning", "Pre-Shared Keys without ECDHE"),
            correctIndex = 0,
            explanation = "PFS derives ephemeral session keys so past intercepted traffic cannot be decrypted retroactively.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "TLS13: 0x00FF..PFS"
        ),
        TacticalQuestion(
            id = "q_014",
            question = "What attack attempts to find two distinct input messages that yield the exact same hash output digest?",
            options = listOf("Birthday Attack (Hash Collision)", "Replay Attack", "Man-in-the-Middle Attack", "Padding Oracle Attack"),
            correctIndex = 0,
            explanation = "The Birthday attack exploits probability theory to find hash collisions in 2^(n/2) operations rather than 2^n.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "HASH: 0x2N2..BIRTHDAY"
        ),
        TacticalQuestion(
            id = "q_015",
            question = "What padding validation flaw in CBC block ciphers allows an attacker to decrypt ciphertext without possessing the key?",
            options = listOf("Padding Oracle Attack", "Side-channel acoustic fault", "Dictionary transposition", "Buffer heap spray"),
            correctIndex = 0,
            explanation = "Padding Oracle attacks leverage server error responses to deduce decrypted byte values one byte at a time.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.EXTREME,
            forensicChecksum = "CBC: 0xPKCS..ORACLE"
        ),
        TacticalQuestion(
            id = "q_016",
            question = "What does the 'GCM' in AES-GCM encryption stand for, providing authenticated encryption with associated data (AEAD)?",
            options = listOf("Galois/Counter Mode", "Generalized Cipher Mechanism", "Graph Conduit Multiplex", "Grid Coordinate Modulation"),
            correctIndex = 0,
            explanation = "Galois/Counter Mode combines Counter mode encryption with universal hashing over a binary Galois field.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "GCM: 0xAEAD..GALOIS"
        ),
        TacticalQuestion(
            id = "q_017",
            question = "In classical polyalphabetic substitution, which cipher uses a keyword and a 26x26 grid of letters known as the Tabula Recta?",
            options = listOf("Vigenère Cipher", "Atbash Cipher", "Playfair Cipher", "Rail Fence Cipher"),
            correctIndex = 0,
            explanation = "The Vigenère cipher uses a repeating keyword to choose different Caesar shift rows in the Tabula Recta.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "VIG: 0x1553..TABULA"
        ),
        TacticalQuestion(
            id = "q_018",
            question = "What is the size of the output hash digest generated by standard SHA-256 in hexadecimal characters?",
            options = listOf("32 characters", "64 characters", "128 characters", "16 characters"),
            correctIndex = 1,
            explanation = "256 bits divided by 4 bits per hex character equals exactly 64 hexadecimal characters.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "SHA-256: 0x64HEX..DIGEST"
        ),
        TacticalQuestion(
            id = "q_019",
            question = "Which post-quantum cryptographic family was selected by NIST for general public-key encryption standards?",
            options = listOf("Lattice-based cryptography (ML-KEM / Kyber)", "DES-EDE3", "Blowfish-448", "MD6 variable-length"),
            correctIndex = 0,
            explanation = "NIST chose lattice-based algorithms like Kyber (ML-KEM) to resist quantum Shor's algorithm attacks.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.EXTREME,
            forensicChecksum = "PQC: 0xKYBER..MLKEM"
        ),
        TacticalQuestion(
            id = "q_020",
            question = "What is an initialization vector (IV) primarily designed to achieve when encrypting data?",
            options = listOf("Ensure identical plaintexts produce distinct ciphertexts", "Speed up CPU hardware acceleration", "Verify recipient identity", "Compress redundant whitespace"),
            correctIndex = 0,
            explanation = "An IV provides initial randomization so identical plaintext blocks encrypt to distinct ciphertexts.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "IV: 0xRAND..ENTROPY"
        ),

        // ==========================================
        // 21-40: NETWORK PROTOCOLS & PACKET TRACING
        // ==========================================
        TacticalQuestion(
            id = "q_021",
            question = "What is the correct flag sequence in the standard TCP 3-way handshake during connection establishment?",
            options = listOf("SYN -> SYN-ACK -> ACK", "ACK -> SYN -> FIN", "SYN -> ACK -> RST", "HELO -> PING -> PONG"),
            correctIndex = 0,
            explanation = "TCP establishes stateful connections through client SYN, server SYN-ACK, and client ACK.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "TCP: 0xSYN..ACK3WAY"
        ),
        TacticalQuestion(
            id = "q_022",
            question = "Which default port is assigned to secure encrypted SSH remote administrative sessions?",
            options = listOf("Port 21", "Port 22", "Port 25", "Port 80"),
            correctIndex = 1,
            explanation = "Port 22 is the IANA standard default port for SSH remote management.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "PORT: 0x0016..SSH22"
        ),
        TacticalQuestion(
            id = "q_023",
            question = "An attacker broadcasts spoofed ARP responses to link their MAC address with a target gateway's IP address. What is this attack called?",
            options = listOf("ARP Cache Poisoning / Spoofing", "DNS Zone Transfer", "BGP Hijacking", "NTP Amplification"),
            correctIndex = 0,
            explanation = "ARP poisoning intercepts Layer 2 network frames by associating the attacker's MAC address with a legit IP.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "ARP: 0xL2..SPOOF"
        ),
        TacticalQuestion(
            id = "q_024",
            question = "Which DNS record type specifies the IPv6 address mapping for a requested domain hostname?",
            options = listOf("A Record", "AAAA (Quad-A) Record", "CNAME Record", "MX Record"),
            correctIndex = 1,
            explanation = "A records map IPv4 (32-bit), whereas AAAA records map 128-bit IPv6 addresses.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "DNS: 0xAAAA..IPV6"
        ),
        TacticalQuestion(
            id = "q_025",
            question = "What routing protocol governs autonomous data exchange between Internet Service Providers (Autonomous Systems)?",
            options = listOf("BGP (Border Gateway Protocol)", "RIP (Routing Information Protocol)", "OSPF (Open Shortest Path First)", "DHCP"),
            correctIndex = 0,
            explanation = "BGP is the exterior gateway protocol that manages inter-domain routing across autonomous systems.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "BGP: 0xAS..EXTERIOR"
        ),
        TacticalQuestion(
            id = "q_026",
            question = "In Wireshark or tcpdump, what does an excessive surge of SYN packets without subsequent ACKs typically indicate?",
            options = listOf("SYN Flood Denial of Service attack", "Normal DNS resolution query", "Successful FTP passive download", "NTP clock synchronization"),
            correctIndex = 0,
            explanation = "A SYN flood exhausts server TCP half-open connection queues by never completing the 3-way handshake.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "PCAP: 0xDOS..SYNFLOOD"
        ),
        TacticalQuestion(
            id = "q_027",
            question = "What OSI layer do routers primarily operate at when forwarding IP packets based on logical network addresses?",
            options = listOf("Layer 2 (Data Link)", "Layer 3 (Network)", "Layer 4 (Transport)", "Layer 7 (Application)"),
            correctIndex = 1,
            explanation = "Layer 3 (Network) handles logical addressing and packet routing across subnets.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "OSI: 0xL3..ROUTER"
        ),
        TacticalQuestion(
            id = "q_028",
            question = "What network decoy system is intentionally deployed with vulnerabilities to lure, detect, and analyze adversarial tactics?",
            options = listOf("Honeypot", "Bastion Host", "DMZ Proxy", "Air Gap"),
            correctIndex = 0,
            explanation = "Honeypots emulate production assets to detect unauthorized probes without hosting operational data.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "DECOY: 0xHONEY..POT"
        ),
        TacticalQuestion(
            id = "q_029",
            question = "What does CIDR notation '/24' in an IPv4 subnet mask translate to in dotted-decimal format?",
            options = listOf("255.255.255.0", "255.255.0.0", "255.0.0.0", "255.255.255.128"),
            correctIndex = 0,
            explanation = "A /24 subnet has 24 network bits set to 1, which corresponds to 255.255.255.0 (256 IP addresses).",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "CIDR: 0xFFFFFF00..24"
        ),
        TacticalQuestion(
            id = "q_030",
            question = "Which ICMP message type is returned when a packet's TTL (Time To Live) field decrements to zero at an intermediary router?",
            options = listOf("Echo Reply (Type 0)", "Time Exceeded (Type 11)", "Destination Unreachable (Type 3)", "Redirect (Type 5)"),
            correctIndex = 1,
            explanation = "Traceroute relies on ICMP Type 11 (Time Exceeded) replies when TTL hits zero at successive hops.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "ICMP: 0xTTL0..EXCEEDED"
        ),
        TacticalQuestion(
            id = "q_031",
            question = "What network port is typically utilized by HTTPS secure web traffic?",
            options = listOf("Port 80", "Port 443", "Port 8080", "Port 23"),
            correctIndex = 1,
            explanation = "Port 443 is assigned by IANA for HTTP over TLS/SSL (HTTPS).",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "PORT: 0x01BB..HTTPS"
        ),
        TacticalQuestion(
            id = "q_032",
            question = "What security extension adds cryptographic validation to DNS responses to prevent DNS cache poisoning?",
            options = listOf("DNSSEC", "DoH (DNS over HTTPS)", "mDNS", "DDNS"),
            correctIndex = 0,
            explanation = "DNSSEC uses digital signatures on DNS resource record sets to verify authenticity and integrity.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "DNS: 0xSEC..RRSET"
        ),
        TacticalQuestion(
            id = "q_033",
            question = "What stealth Nmap scan technique sends TCP packets with SYN, FIN, and PUSH flags all enabled simultaneously?",
            options = listOf("Xmas Scan (-sX)", "Null Scan (-sN)", "SYN Stealth Scan (-sS)", "ACK Scan (-sA)"),
            correctIndex = 0,
            explanation = "The Xmas tree scan lights up all unusual flags (FIN, PSH, URG) to elicit distinct RFC 793 responses from closed ports.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "NMAP: 0xXMAS..FLAGS"
        ),
        TacticalQuestion(
            id = "q_034",
            question = "What is the standard maximum transmission unit (MTU) packet size for standard Ethernet frame payloads?",
            options = listOf("1500 bytes", "9000 bytes", "512 bytes", "65535 bytes"),
            correctIndex = 0,
            explanation = "Standard Ethernet framing establishes a maximum Layer 3 payload MTU of 1500 bytes.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "MTU: 0x1500..FRAME"
        ),
        TacticalQuestion(
            id = "q_035",
            question = "In asymmetric traffic analysis, what is an active beacon communicating periodically with an external C2 server called?",
            options = listOf("C2 Heartbeat / Beaconing", "Buffer Overrun", "SQL Injection Loop", "MAC Harvester"),
            correctIndex = 0,
            explanation = "Malware agents establish periodic outbound HTTP/DNS heartbeats known as beaconing to receive instructions.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "C2: 0xBEACON..INTERVAL"
        ),
        TacticalQuestion(
            id = "q_036",
            question = "Which protocol is used by host devices to automatically obtain an IP address, gateway, and DNS servers on a local network?",
            options = listOf("DHCP (Dynamic Host Configuration Protocol)", "SNMP", "SMTP", "LDAP"),
            correctIndex = 0,
            explanation = "DHCP automatically allocates IP parameters via DORA (Discover, Offer, Request, Acknowledge).",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "DHCP: 0xDORA..AUTOIP"
        ),
        TacticalQuestion(
            id = "q_037",
            question = "What technique allows an attacker to bypass firewalls by tunneling non-DNS data inside DNS query payloads?",
            options = listOf("DNS Exfiltration / Tunneling", "Port Mirroring", "VLAN Hopping", "BGP Peering"),
            correctIndex = 0,
            explanation = "DNS tunneling encodes commands or extracted data within subdomain labels of standard recursive DNS queries.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "TUNNEL: 0xDNS..BASE32"
        ),
        TacticalQuestion(
            id = "q_038",
            question = "What Wireshark display filter isolates all HTTP POST requests sent across an analyzed capture file?",
            options = listOf("http.request.method == \"POST\"", "tcp.port == 80 && post", "ip.proto == post", "frame.type == http.post"),
            correctIndex = 0,
            explanation = "In Wireshark, 'http.request.method == \"POST\"' filters packets containing HTTP POST verb submissions.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "FILTER: 0xHTTP..POSTREQ"
        ),
        TacticalQuestion(
            id = "q_039",
            question = "What protocol vulnerability allows rogue machines to exhaust a network's available IP address pool?",
            options = listOf("DHCP Starvation Attack", "MAC Flooding", "SYN Drop", "Zero-Window Probe"),
            correctIndex = 0,
            explanation = "DHCP starvation sends spoofed MAC requests rapidly until all DHCP lease pool addresses are exhausted.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "DHCP: 0xEXHAUST..POOL"
        ),
        TacticalQuestion(
            id = "q_040",
            question = "What is the loopback IPv4 address reserved for a system's internal local communications?",
            options = listOf("127.0.0.1", "192.168.1.1", "10.0.0.1", "172.16.0.1"),
            correctIndex = 0,
            explanation = "127.0.0.1 represents localhost within the 127.0.0.0/8 loopback block.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "IP: 0x7F000001..LOCALHOST"
        ),

        // ==========================================
        // 41-60: DIGITAL FORENSICS & MEMORY ANALYSIS
        // ==========================================
        TacticalQuestion(
            id = "q_041",
            question = "What header magic bytes (first 2 bytes) identify a Windows Portable Executable (PE) binary file in hexadecimal?",
            options = listOf("4D 5A ('MZ')", "7F 45 ('\\x7fE')", "50 4B ('PK')", "FF D8 ('\\xff\\xd8')"),
            correctIndex = 0,
            explanation = "Windows executable files begin with '4D 5A' (ASCII 'MZ'), honoring MS-DOS architect Mark Zbikowski.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "MAGIC: 0x4D5A..MZPE"
        ),
        TacticalQuestion(
            id = "q_042",
            question = "What first 4 bytes identify an ELF (Executable and Linkable Format) binary commonly used in Linux systems?",
            options = listOf("7F 45 4C 46", "4D 5A 90 00", "25 50 44 46", "89 50 4E 47"),
            correctIndex = 0,
            explanation = "Linux ELF binaries start with 0x7F followed by ASCII 'ELF' (0x45 0x4C 0x46).",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "ELF: 0x7F454C46..NIX"
        ),
        TacticalQuestion(
            id = "q_043",
            question = "During digital incident response, what is the 'Order of Volatility' guideline for evidence acquisition?",
            options = listOf("Acquire most volatile data first (RAM before disk)", "Acquire non-volatile backup tapes first", "Power down device immediately before memory capture", "Format swap drive to isolate malware"),
            correctIndex = 0,
            explanation = "RFC 3227 establishes that volatile data (CPU registers, cache, RAM) must be gathered before persistent storage.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "ORDER: 0xRFC3227..VOLATILE"
        ),
        TacticalQuestion(
            id = "q_044",
            question = "Which open-source memory forensics framework is widely used to analyze physical RAM dumps and extract rogue processes?",
            options = listOf("Volatility Framework", "Wireshark", "Metasploit", "Aircrack-ng"),
            correctIndex = 0,
            explanation = "Volatility is the world's standard Python framework for extracting artifacts from raw volatile memory dumps.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "VOL: 0xMEM..DUMPPLUGIN"
        ),
        TacticalQuestion(
            id = "q_045",
            question = "What NTFS file system artifact contains metadata, timestamps (MACB), and cluster locations for every file on the volume?",
            options = listOf("MFT (\\\$Master File Table)", "\\\$LogFile", "\\\$Bitmap", "\\\$Boot"),
            correctIndex = 0,
            explanation = "The \\\$MFT is the core database of NTFS, allocating records containing standard attributes and file data.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "NTFS: 0xMFT..ATTR1024"
        ),
        TacticalQuestion(
            id = "q_046",
            question = "What is the residual data remaining in the unused portion of a storage sector after a file has been written called?",
            options = listOf("File Slack (Slack Space)", "RAM Cache", "Swap Segment", "HPA (Host Protected Area)"),
            correctIndex = 0,
            explanation = "Slack space is the unused gap between the end of physical file data and the end of the assigned disk cluster.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "SLACK: 0xCLUSTER..GAP"
        ),
        TacticalQuestion(
            id = "q_047",
            question = "In steganography, which technique conceals secret messages inside image pixel data with minimal visual distortion?",
            options = listOf("Least Significant Bit (LSB) insertion", "Homomorphic encryption", "Hamming distance dilation", "RGB palette inversion"),
            correctIndex = 0,
            explanation = "LSB steganography modifies the lowest-order bit of color channels, causing imperceptible pixel value shifts.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "STEG: 0xLSB..BITINSERT"
        ),
        TacticalQuestion(
            id = "q_048",
            question = "What Windows artifact records application execution paths, run counts, and last execution timestamp to optimize OS performance?",
            options = listOf("Prefetch (.pf) files", "Recycle Bin", "Volume Shadow Copies", "Event Log Security.evtx"),
            correctIndex = 0,
            explanation = "Windows Prefetch records the past 1024 executed applications in C:\\Windows\\Prefetch with execution metrics.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "PF: 0xPREFETCH..PF8"
        ),
        TacticalQuestion(
            id = "q_049",
            question = "What file recovery process reconstructs files based purely on header and footer signatures without file system metadata?",
            options = listOf("File Carving", "Zero-Filling", "De-duplication", "Disk Defragmentation"),
            correctIndex = 0,
            explanation = "File carving parses raw sectors to detect known magic bytes (e.g., JPEG 0xFFD8 to 0xFFD9) and extract unlinked files.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "CARVE: 0xSIG..RECOVER"
        ),
        TacticalQuestion(
            id = "q_050",
            question = "What cryptographic integrity practice must be documented throughout evidence handling to ensure court admissibility?",
            options = listOf("Chain of Custody & Hash Verification", "Live Memory Overwrite", "Air-drop sync", "Periodic disk defragmentation"),
            correctIndex = 0,
            explanation = "Chain of Custody documents who accessed physical evidence, backed by matching forensic hashes (SHA-256).",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "EVID: 0xCUSTODY..HASH"
        ),
        TacticalQuestion(
            id = "q_051",
            question = "What magic bytes identify a standard ZIP archive or APK/JAR file?",
            options = listOf("50 4B 03 04 ('PK..')", "25 50 44 46 ('%PDF')", "89 50 4E 47 ('\\x89PNG')", "FF FB 90 44"),
            correctIndex = 0,
            explanation = "ZIP files open with 0x50 0x4B 0x03 0x04, named after PKZIP creator Phil Katz.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "ZIP: 0x504B0304..ARCH"
        ),
        TacticalQuestion(
            id = "q_052",
            question = "In Linux memory forensics, which virtual filesystem provides live kernel and process diagnostic information?",
            options = listOf("/proc", "/etc", "/var/log", "/boot"),
            correctIndex = 0,
            explanation = "/proc is a pseudo-filesystem containing real-time kernel data structures and running process memory maps.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "PROC: 0xVFS..KERNELPROC"
        ),
        TacticalQuestion(
            id = "q_053",
            question = "What Windows Event Log ID records a successful user account authentication?",
            options = listOf("Event ID 4624", "Event ID 4625", "Event ID 7045", "Event ID 1102"),
            correctIndex = 0,
            explanation = "Security Event 4624 records successful logons, whereas 4625 logs failed logon attempts.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "EVT: 0x4624..LOGONOK"
        ),
        TacticalQuestion(
            id = "q_054",
            question = "What process injection technique creates a suspended legitimate process and replaces its memory image with malicious code?",
            options = listOf("Process Hollowing (RunPE)", "DLL Side-Loading", "Reflective DLL Injection", "Hook Injection"),
            correctIndex = 0,
            explanation = "Process hollowing unmaps (hollows) a legitimate process like svchost.exe and writes malware into its address space.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "INJECT: 0xHOLLOW..RUNPE"
        ),
        TacticalQuestion(
            id = "q_055",
            question = "What timestamp manipulation tactic do adversaries employ to blend malicious files with legitimate OS binaries?",
            options = listOf("Timestomping", "Salting", "Hashing", "Entropy Padding"),
            correctIndex = 0,
            explanation = "Timestomping alters a file's Modified, Accessed, Created, and Birth (\\\$STANDARD_INFORMATION) timestamps.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "MACE: 0xTIMESTOMP..SINFO"
        ),
        TacticalQuestion(
            id = "q_056",
            question = "In Android forensics, what is the primary SQLite database where app preferences and structured user data reside?",
            options = listOf("/data/data/<package_name>/databases/", "/system/bin/", "/storage/emulated/0/DCIM/", "/etc/security/cacerts/"),
            correctIndex = 0,
            explanation = "Android applications store private SQLite databases and Room schemas under /data/data/<package>/databases/.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "ANDROID: 0xAPPDB..SQLITE"
        ),
        TacticalQuestion(
            id = "q_057",
            question = "Which memory region contains dynamically allocated memory created during execution via malloc() or new?",
            options = listOf("Heap", "Stack", "Text / Code segment", "BSS segment"),
            correctIndex = 0,
            explanation = "The heap accommodates dynamically allocated memory at runtime, while the stack handles local function call frames.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "MEM: 0xHEAP..DYNAMIC"
        ),
        TacticalQuestion(
            id = "q_058",
            question = "What is the term for calculating the degree of randomness in a file segment to detect encrypted or packed payloads?",
            options = listOf("Shannon Entropy calculation", "MD5 check", "Hamming weight", "Levenshtein distance"),
            correctIndex = 0,
            explanation = "High Shannon entropy (approaching 8.0 bits per byte) indicates compressed, packed, or encrypted data.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "ENTROPY: 0xSHANNON..8BITS"
        ),
        TacticalQuestion(
            id = "q_059",
            question = "What hardware write-blocker ensures evidence drives remain bit-for-bit unchanged during forensic acquisition?",
            options = listOf("Hardware Write-Blocker (Forensic Bridge)", "Network Switch", "SATA Multiplexer", "ECC Ram Buffer"),
            correctIndex = 0,
            explanation = "A hardware write-blocker physically intercepts and discards write commands to preserve disk integrity.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "HW: 0xWRITEBLOCK..BRIDGE"
        ),
        TacticalQuestion(
            id = "q_060",
            question = "What Windows registry hive stores per-user configuration settings and MRU (Most Recently Used) software histories?",
            options = listOf("NTUSER.DAT (HKEY_CURRENT_USER)", "SYSTEM hive", "SAM hive", "SECURITY hive"),
            correctIndex = 0,
            explanation = "NTUSER.DAT in the user profile directory tracks user execution history, typed paths, and recent documents.",
            category = "MEMORY_LOG",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "REG: 0xNTUSER..MRU"
        ),

        // ==========================================
        // 61-80: MALWARE ANALYSIS & EXPLOIT DEFENSE
        // ==========================================
        TacticalQuestion(
            id = "q_061",
            question = "What memory corruption vulnerability occurs when input data exceeds allocated buffer capacity, overwriting the return instruction pointer?",
            options = listOf("Buffer Overflow", "SQL Injection", "Cross-Site Scripting (XSS)", "XML External Entity (XXE)"),
            correctIndex = 0,
            explanation = "Classic stack-based buffer overflows overwrite the saved EIP/RIP return address to redirect control flow.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "VULN: 0xOVERFLOW..EIP"
        ),
        TacticalQuestion(
            id = "q_062",
            question = "What OS defense mechanism randomizes the memory addresses of stack, heap, and libraries to hinder exploit payloads?",
            options = listOf("ASLR (Address Space Layout Randomization)", "DEP (Data Execution Prevention)", "SACL (System Access Control List)", "CORS"),
            correctIndex = 0,
            explanation = "ASLR randomizes target addresses upon boot/launch so attackers cannot reliably jump to static shellcode locations.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "DEF: 0xASLR..RANDOMADDR"
        ),
        TacticalQuestion(
            id = "q_063",
            question = "What security feature marks memory regions (like the stack) as non-executable to prevent injected code execution?",
            options = listOf("DEP / NX (No-Execute) Bit", "RAID 5", "ECC Memory", "DMA Protection"),
            correctIndex = 0,
            explanation = "Data Execution Prevention (DEP) hardware-enforces the NX bit so CPU faults occur if code is executed on the stack.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "DEF: 0xDEP..NXBIT"
        ),
        TacticalQuestion(
            id = "q_064",
            question = "When DEP prevents direct shellcode execution, what technique chains together existing executable code snippets ending in 'ret'?",
            options = listOf("ROP (Return-Oriented Programming)", "Heap Spraying", "NOP Sled Injection", "Format String Exploitation"),
            correctIndex = 0,
            explanation = "ROP repurposes short instruction sequences ('gadgets') already present in memory that end with a ret instruction.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "EXP: 0xROP..GADGETS"
        ),
        TacticalQuestion(
            id = "q_065",
            question = "What vulnerability occurs when untrusted user input is directly concatenated into a backend database query?",
            options = listOf("SQL Injection (SQLi)", "Path Traversal", "Insecure Deserialization", "SSRF"),
            correctIndex = 0,
            explanation = "SQL injection allows attackers to manipulate query logic via unescaped string concatenation (' OR '1'='1).",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "OWASP: 0xSQLI..OR1EQUALS1"
        ),
        TacticalQuestion(
            id = "q_066",
            question = "What is the primary remediation against SQL injection vulnerabilities in modern software development?",
            options = listOf("Parameterized Queries / Prepared Statements", "Client-side regex checking", "Hiding error messages", "Restarting SQL service nightly"),
            correctIndex = 0,
            explanation = "Prepared statements treat input strictly as parameters/data rather than executable SQL syntax.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "DEF: 0xPARAM..PREPSTATEMENT"
        ),
        TacticalQuestion(
            id = "q_067",
            question = "What type of malware installs at kernel ring 0 or hypervisor level to conceal unauthorized processes from the OS?",
            options = listOf("Rootkit", "Adware", "Macro virus", "Keylogger"),
            correctIndex = 0,
            explanation = "Kernel rootkits hook system calls or modify kernel tables (DKOM) to hide processes and files from security tools.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "MAL: 0xROOTKIT..RING0"
        ),
        TacticalQuestion(
            id = "q_068",
            question = "What is an undiscovered software security flaw with zero days of vendor patch availability called?",
            options = listOf("Zero-Day Vulnerability", "Known CVE", "Patch Tuesday Hotfix", "Legacy Exploit"),
            correctIndex = 0,
            explanation = "A zero-day vulnerability is unknown to the vendor, meaning zero days have passed since a fix was issued.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "VULN: 0x0DAY..UNPATCHED"
        ),
        TacticalQuestion(
            id = "q_069",
            question = "What pattern of assembly opcode 0x90 is frequently placed before shellcode to safely slide the execution pointer?",
            options = listOf("NOP Sled (No-Operation)", "Stack Canary", "Trap Flag", "Int 3 Breakpoint"),
            correctIndex = 0,
            explanation = "A NOP sled (0x90 in x86) lets the CPU slide sequentially toward the exploit shellcode.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "SHELL: 0x9090..NOPSLED"
        ),
        TacticalQuestion(
            id = "q_070",
            question = "What security control places an unpredictable integer before the saved stack frame pointer to detect buffer overflows?",
            options = listOf("Stack Canary / Cookie", "Address Translation", "Thread Local Storage", "Heap Allocator Tag"),
            correctIndex = 0,
            explanation = "A stack canary is verified before function return; if altered by an overflow, execution halts immediately.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "DEF: 0xCANARY..COOKIE"
        ),
        TacticalQuestion(
            id = "q_071",
            question = "What MITRE ATT&CK tactic category describes an adversary seeking to maintain their footprint across system reboots?",
            options = listOf("Persistence (TA0003)", "Reconnaissance (TA0043)", "Initial Access (TA0001)", "Impact (TA0040)"),
            correctIndex = 0,
            explanation = "Persistence techniques (registry run keys, scheduled tasks, startup daemons) maintain access through reboots.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "MITRE: 0xTA0003..PERSIST"
        ),
        TacticalQuestion(
            id = "q_072",
            question = "What malware family encrypts user files and demands payment in cryptocurrency for the decryption key?",
            options = listOf("Ransomware", "Worm", "Spyware", "Logic Bomb"),
            correctIndex = 0,
            explanation = "Ransomware leverages asymmetric/symmetric encryption combinations to lock files and extort ransoms.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "MAL: 0xRANSOM..CRYPTOEXTORT"
        ),
        TacticalQuestion(
            id = "q_073",
            question = "What static analysis tool inspects disassembly and decompiles binary machine code into pseudo-C representation?",
            options = listOf("Ghidra / IDA Pro", "Wireshark", "Nmap", "Metasploit"),
            correctIndex = 0,
            explanation = "Ghidra (developed by NSA) and IDA Pro are premier reverse engineering disassemblers and decompiler suites.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "RE: 0xGHIDRA..DECOMPILE"
        ),
        TacticalQuestion(
            id = "q_074",
            question = "What technique checks if code is running inside a virtual machine or debugger before executing malicious logic?",
            options = listOf("Anti-Analysis / Anti-VM Evasion", "Port Knocking", "Fast Flux DNS", "DLL Injection"),
            correctIndex = 0,
            explanation = "Anti-VM checks detect hypervisor artifacts (e.g., cpuid hypervisor flag, VMware guest tools) to evade sandboxes.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "EVADE: 0xANTIVM..HYPERVISOR"
        ),
        TacticalQuestion(
            id = "q_075",
            question = "What vulnerability occurs when an application executes commands on the underlying operating system using unsanitized user input?",
            options = listOf("OS Command Injection", "Clickjacking", "CORS misconfiguration", "IDOR"),
            correctIndex = 0,
            explanation = "Command injection appends shell operators (e.g. `; rm -rf /`) into system calls executed by the server.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "OWASP: 0xCMDI..SHELLEXEC"
        ),
        TacticalQuestion(
            id = "q_076",
            question = "What web attack forces an authenticated user's browser to execute unauthorized state-changing actions on a trusted site?",
            options = listOf("CSRF (Cross-Site Request Forgery)", "Directory Traversal", "Slowloris", "Smurf Attack"),
            correctIndex = 0,
            explanation = "CSRF exploits session cookies automatically attached by browsers to execute unauthorized actions.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "OWASP: 0xCSRF..FORGERY"
        ),
        TacticalQuestion(
            id = "q_077",
            question = "What mechanism mitigates CSRF attacks by validating a unique, unpredictable secret token in every mutating request?",
            options = listOf("Anti-CSRF Synchronizer Token", "Base64 cookie encoding", "IP filtering", "Disabling JavaScript"),
            correctIndex = 0,
            explanation = "Synchronizer tokens verify that form submissions originated from the legitimate application interface.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "DEF: 0xCSRF..TOKEN"
        ),
        TacticalQuestion(
            id = "q_078",
            question = "What Linux security module restricts program access through per-program profiles enforcing fine-grained system call limits?",
            options = listOf("AppArmor / SELinux", "iptables", "systemd", "cron"),
            correctIndex = 0,
            explanation = "SELinux and AppArmor enforce Mandatory Access Control (MAC) policies restricting process capabilities.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "SEC: 0xSELINUX..MACPOLICY"
        ),
        TacticalQuestion(
            id = "q_079",
            question = "What file-less attack executes code entirely in memory via PowerShell or WMI without touching the physical hard disk?",
            options = listOf("Living off the Land (LotL) / In-Memory Execution", "Macro Infection", "Boot Sector Overwrite", "Air-Gap Bridging"),
            correctIndex = 0,
            explanation = "LotL attacks utilize built-in administrative binaries (LOLBins like powershell.exe) to execute without writing binaries.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "LOTL: 0xMEMEXEC..LOLBINS"
        ),
        TacticalQuestion(
            id = "q_080",
            question = "What software architectural pattern places untrusted user code inside a strictly restricted, isolated runtime sandbox?",
            options = listOf("Sandboxing (Principle of Least Privilege)", "Monolithic deployment", "Zero-Copy mapping", "Root elevation"),
            correctIndex = 0,
            explanation = "Sandboxing isolates execution environments using seccomp, namespaces, and cgroups to constrain damage.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "DEF: 0xSANDBOX..SECCOMP"
        ),

        // ==========================================
        // 81-100: NEURAL ARCHITECTURE & ADVERSARIAL AI
        // ==========================================
        TacticalQuestion(
            id = "q_081",
            question = "What attack generates subtle, imperceptible noise added to inputs to cause neural networks to misclassify outputs with high confidence?",
            options = listOf("Adversarial Perturbation (e.g. FGSM)", "Model Quantization", "Batch Normalization", "Gradient Clipping"),
            correctIndex = 0,
            explanation = "The Fast Gradient Sign Method (FGSM) calculates input gradients to craft adversarial perturbations that mislead neural models.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "AI: 0xFGSM..PERTURB"
        ),
        TacticalQuestion(
            id = "q_082",
            question = "What technique attempts to reconstruct training data or sensitive personal samples by repeatedly querying a trained model's API?",
            options = listOf("Model Inversion Attack", "Dropout Regularization", "Fine-Tuning", "Backpropagation"),
            correctIndex = 0,
            explanation = "Model inversion leverages confidence scores to synthesize approximations of original training dataset images/records.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "AI: 0xINVERSION..RECONSTRUCT"
        ),
        TacticalQuestion(
            id = "q_083",
            question = "What security risk occurs when untrusted training data containing hidden triggers is deliberately fed to a machine learning model?",
            options = listOf("Data Poisoning / Neural Backdoor", "Gradient Descent Stalemate", "Overfitting to Validation", "Token Expiry"),
            correctIndex = 0,
            explanation = "Poisoning embeds a hidden backdoor trigger that forces specified adversarial outputs only when the trigger is present.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "AI: 0xPOISON..BACKDOOR"
        ),
        TacticalQuestion(
            id = "q_084",
            question = "What technique uses crafted text inputs to bypass guardrails and system instructions in Large Language Models?",
            options = listOf("Prompt Injection / Jailbreaking", "SQL Truncation", "Buffer Smashing", "ARP Reflection"),
            correctIndex = 0,
            explanation = "Prompt injection manipulates LLM instruction hierarchy, tricking the model into ignoring foundational safety constraints.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "LLM: 0xPROMPT..JAILBREAK"
        ),
        TacticalQuestion(
            id = "q_085",
            question = "What privacy-preserving framework allows machine learning models to train across distributed edge nodes without sharing raw data?",
            options = listOf("Federated Learning", "Centralized Data Lake", "FTP Synchronization", "Broadcast Mirroring"),
            correctIndex = 0,
            explanation = "Federated Learning trains model weights locally on client devices, transmitting only encrypted weight updates to servers.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "PRIV: 0xFEDERATED..LEARNING"
        ),
        TacticalQuestion(
            id = "q_086",
            question = "What differential privacy technique injects calibrated statistical noise into query outputs to prevent individual identification?",
            options = listOf("Differential Privacy (Laplace / Gaussian noise)", "SHA Hashing", "Base64 serialization", "Quantized pruning"),
            correctIndex = 0,
            explanation = "Differential privacy bounds privacy loss (epsilon) by adding mathematical noise to aggregated query outputs.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "DP: 0xEPSILON..LAPLACE"
        ),
        TacticalQuestion(
            id = "q_087",
            question = "In neural architecture, what mechanism dynamically weighs the relevance of different tokens across a long context sequence?",
            options = listOf("Self-Attention (Transformer architecture)", "Perceptron bias", "Max pooling", "Relu rectification"),
            correctIndex = 0,
            explanation = "The Self-Attention mechanism in Transformers computes Query-Key-Value dot products across token embeddings.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "TRANS: 0xQKV..ATTENTION"
        ),
        TacticalQuestion(
            id = "q_088",
            question = "What attack attempts to determine whether a specific individual's record was part of a proprietary model's private training dataset?",
            options = listOf("Membership Inference Attack", "Side-channel acoustic dump", "DDoS amplification", "DNS cache poisoning"),
            correctIndex = 0,
            explanation = "Membership inference exploits models exhibiting higher confidence on data points seen during training.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "AI: 0xMEMBER..INFERENCE"
        ),
        TacticalQuestion(
            id = "q_089",
            question = "What cybersecurity principle states that every request must be fully authenticated, authorized, and encrypted regardless of network perimeter?",
            options = listOf("Zero Trust Architecture (ZTA)", "Perimeter Defense", "Implicit Trust", "Open Subnet Model"),
            correctIndex = 0,
            explanation = "NIST SP 800-207 Zero Trust enforces continuous verification: 'never trust, always verify'.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "ZTA: 0xZEROTRUST..VERIFY"
        ),
        TacticalQuestion(
            id = "q_090",
            question = "What attack clones a proprietary AI model's functionality by querying it with thousands of inputs and training a student model on the responses?",
            options = listOf("Model Stealing / Extraction Attack", "Parameter Quantization", "Feature Attribution", "Dropout Stagnation"),
            correctIndex = 0,
            explanation = "Model extraction steals intellectual property by using API outputs as pseudo-labels for training a surrogate model.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "AI: 0xEXTRACTION..SURROGATE"
        ),
        TacticalQuestion(
            id = "q_091",
            question = "What security vulnerability in third-party software packages (e.g. npm, PyPI) injects malware into upstream application builds?",
            options = listOf("Software Supply Chain Attack", "Clickjacking", "Local Session Poisoning", "CSS Exfiltration"),
            correctIndex = 0,
            explanation = "Supply chain attacks (like SolarWinds or malicious packages) compromise upstream dependencies to infect targets.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "SUPPLY: 0xCHAIN..UPSTREAM"
        ),
        TacticalQuestion(
            id = "q_092",
            question = "In AI alignment, what term describes a model that solves the literal objective given rather than the human designer's actual intent?",
            options = listOf("Specification Gaming (Reward Hacking)", "Catastrophic Forgetting", "Underfitting", "Stochastic Drift"),
            correctIndex = 0,
            explanation = "Specification gaming occurs when an autonomous agent exploits loopholes in a reward function with unintended actions.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "ALIGN: 0xREWARD..GAMING"
        ),
        TacticalQuestion(
            id = "q_093",
            question = "What hardware security module (HSM) or enclave creates an isolated execution environment whose memory is encrypted from OS root?",
            options = listOf("Trusted Execution Environment (TEE / Enclave)", "BIOS Flash ROM", "RAID Array Controller", "Graphics VRAM"),
            correctIndex = 0,
            explanation = "TEEs (such as ARM TrustZone or Intel SGX) cryptographically isolate sensitive code and memory from the host OS.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "HW: 0xTEE..ENCLAVE"
        ),
        TacticalQuestion(
            id = "q_094",
            question = "What technique exfiltrates sensitive data from an air-gapped system using ultrasonic audio pulses inaudible to human ears?",
            options = listOf("Acoustic Covert Channel", "Fiber Loopback", "BGP Leaking", "VLAN Hopping"),
            correctIndex = 0,
            explanation = "Acoustic covert channels transmit data through high-frequency speaker pulses captured by nearby microphones.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "AIRGAP: 0xACOUSTIC..ULTRASONIC"
        ),
        TacticalQuestion(
            id = "q_095",
            question = "What cryptographic proof allows a prover to demonstrate knowledge of a secret without revealing the secret itself?",
            options = listOf("Zero-Knowledge Proof (ZKP)", "Public Key Infrastructure (PKI)", "Symmetric Block Cipher", "Hash Digest Carve"),
            correctIndex = 0,
            explanation = "Zero-Knowledge Proofs (like zk-SNARKs) prove validity of a statement without disclosing the underlying witness data.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.HARD,
            forensicChecksum = "ZKP: 0xSNARK..WITNESS"
        ),
        TacticalQuestion(
            id = "q_096",
            question = "What framework maps out the complete lifecycle of a cyber intrusion from initial reconnaissance to target impact?",
            options = listOf("Lockheed Martin Cyber Kill Chain", "OSI Model", "Agile Scrum Board", "TCP Stack"),
            correctIndex = 0,
            explanation = "The Cyber Kill Chain breaks attacks down: Recon, Weaponization, Delivery, Exploitation, Install, C2, Actions.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "KILL: 0xCHAIN..7STAGES"
        ),
        TacticalQuestion(
            id = "q_097",
            question = "What type of attack monitors electromagnetic radiation emitted by computer screens or cables to reconstruct displayed content?",
            options = listOf("TEMPEST / Side-Channel Eavesdropping", "Phishing", "Man-in-the-Browser", "DNS Spoofing"),
            correctIndex = 0,
            explanation = "TEMPEST attacks capture Van Eck phreaking RF emissions from monitors to reconstruct displayed video without contact.",
            category = "NETWORK_TRACE",
            difficulty = ThreatLevel.EXTREME,
            forensicChecksum = "TEMPEST: 0xRF..VANECK"
        ),
        TacticalQuestion(
            id = "q_098",
            question = "What is the term for unexpected emergent behavior in neural models that only manifests past a certain parameter and compute scale?",
            options = listOf("Emergent Capabilities", "Gradient Saturation", "Quantization Noise", "Token Hallucination"),
            correctIndex = 0,
            explanation = "Emergence describes qualitative jumps in model abilities (like reasoning) that appear abruptly at scale.",
            category = "NEURAL_SCHEMATIC",
            difficulty = ThreatLevel.NORMAL,
            forensicChecksum = "EMERGE: 0xSCALE..CAPABILITY"
        ),
        TacticalQuestion(
            id = "q_099",
            question = "What technique prevents replay attacks by ensuring each signed transaction or message includes a strictly incrementing, non-reusable counter?",
            options = listOf("Nonce (Number used Once) / Timestamp Check", "Static Shared Secret", "DNS CNAME lookup", "Base64 Padding"),
            correctIndex = 0,
            explanation = "A nonce or cryptographic counter guarantees each authenticated transaction can only be validated once.",
            category = "CRYPTOGRAPHY",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "NONCE: 0xONCE..NOREPLAY"
        ),
        TacticalQuestion(
            id = "q_100",
            question = "In the NYXASTRIX tactical lore, what is the designation of the central synthetic neural intelligence orchestrating metropolitan grid breaches?",
            options = listOf("Nyx (The Central Synthetic Consciousness)", "Ares", "Prometheus", "Cerberus"),
            correctIndex = 0,
            explanation = "Nyx is the emergent autonomous synthetic grid entity at the core of the Chapter 5 Architect mainframe.",
            category = "ROOT_SIGNATURE",
            difficulty = ThreatLevel.EASY,
            forensicChecksum = "NYX: 0x0001..ARCHITECT"
        )
    )

    /**
     * Returns a random selection of [count] questions from the 100-question pool,
     * ensuring no duplicates within the returned list.
     */
    fun getRandomQuestions(count: Int, seed: Long? = null): List<TacticalQuestion> {
        val rand = if (seed != null) Random(seed) else Random.Default
        val safeCount = count.coerceIn(1, ALL_QUESTIONS.size)
        return ALL_QUESTIONS.shuffled(rand).take(safeCount)
    }

    /**
     * Returns a single random question, optionally filtered by category or threat level.
     */
    fun getRandomQuestion(
        category: String? = null,
        difficulty: ThreatLevel? = null,
        seed: Long? = null
    ): TacticalQuestion {
        val rand = if (seed != null) Random(seed) else Random.Default
        var pool = ALL_QUESTIONS
        if (category != null) {
            val catFiltered = pool.filter { it.category.equals(category, ignoreCase = true) }
            if (catFiltered.isNotEmpty()) pool = catFiltered
        }
        if (difficulty != null) {
            val diffFiltered = pool.filter { it.difficulty == difficulty }
            if (diffFiltered.isNotEmpty()) pool = diffFiltered
        }
        return pool.random(rand)
    }

    /**
     * Looks up a question by its unique identifier (e.g., "q_001" to "q_100").
     */
    fun getQuestionById(id: String): TacticalQuestion? {
        return ALL_QUESTIONS.firstOrNull { it.id == id }
    }

    /**
     * Maps a TacticalQuestion directly to an InvestigationClue for the responsive grid.
     */
    fun mapQuestionToInvestigationClue(
        question: TacticalQuestion,
        sector: GridPosition,
        isKeyEvidence: Boolean = false,
        isDiscovered: Boolean = true
    ): InvestigationClue {
        val clueCategory = when (question.category) {
            "CRYPTOGRAPHY" -> ClueCategory.CIPHER_FRAGMENT
            "NETWORK_TRACE" -> ClueCategory.NETWORK_TRACE
            "MEMORY_LOG" -> ClueCategory.MEMORY_LOG
            "NEURAL_SCHEMATIC" -> ClueCategory.NEURAL_SCHEMATIC
            else -> ClueCategory.ROOT_SIGNATURE
        }

        return InvestigationClue(
            id = "clue_${question.id}",
            title = question.question.take(45).let { if (it.length >= 45) "$it..." else it },
            description = question.question,
            category = clueCategory,
            threatLevel = question.difficulty,
            isSolved = false,
            isKeyEvidence = isKeyEvidence,
            unlockedInsight = question.explanation,
            forensicChecksum = question.forensicChecksum,
            nodeAddress = "0x${question.id.removePrefix("q_").uppercase()}",
            isDiscovered = isDiscovered,
            discoveredSector = sector
        )
    }

    /**
     * Generates a dynamic set of [count] investigation clues randomly sampled
     * from the 100 questions.
     */
    fun generateRandomInvestigationClues(
        count: Int = 4,
        seed: Long? = null
    ): List<InvestigationClue> {
        val questions = getRandomQuestions(count, seed)
        val defaultPositions = listOf(
            GridPosition(2, 2),
            GridPosition(1, 3),
            GridPosition(3, 3),
            GridPosition(4, 1),
            GridPosition(1, 1),
            GridPosition(3, 1)
        )

        return questions.mapIndexed { index, question ->
            val pos = defaultPositions.getOrElse(index) { GridPosition(index % 5, index / 5) }
            mapQuestionToInvestigationClue(
                question = question,
                sector = pos,
                isKeyEvidence = index % 2 == 0,
                isDiscovered = index < 2
            )
        }
    }
}
