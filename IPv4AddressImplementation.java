package uri.implementation;

import uri.IPv4Address;

public class IPv4AddressImplementation extends HostImplementation implements IPv4Address {
    private final byte[] octets = new byte[4];

    public IPv4AddressImplementation(String host) {
        super(host);
        String[] parts = host.split("\\.", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid IPv4 address format: wrong number of octets");
        }

        for (int i = 0; i < 4; i++) {
            String part = parts[i];
            if (part.isEmpty()) {
                throw new IllegalArgumentException("IPv4 octet empty at position " + i);
            }

            int value;
            try {
                value = Integer.parseInt(part); // leading zeros allowed here
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("IPv4 octet not a number: " + part);
            }

            if (value < 0 || value > 255) {
                throw new IllegalArgumentException("IPv4 octet out of range: " + value);
            }

            octets[i] = (byte) value;
        }
    }

    @Override
    public byte[] getOctets() {
        return octets.clone();
    }

    @Override
    public String toString() {
        return String.format("%d.%d.%d.%d",
                octets[0] & 0xFF,
                octets[1] & 0xFF,
                octets[2] & 0xFF,
                octets[3] & 0xFF);
    }
}
