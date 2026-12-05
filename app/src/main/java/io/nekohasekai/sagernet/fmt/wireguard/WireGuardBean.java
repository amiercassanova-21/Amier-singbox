package io.nekohasekai.sagernet.fmt.wireguard;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;

public class WireGuardBean extends AbstractBean {

    public String localAddress;
    public String privateKey;
    public String peerPublicKey;
    public String peerPreSharedKey;
    public Integer mtu;
    public String reserved;
    public Integer listenPort;
    public Integer persistentKeepaliveInterval;
    public String udpTimeout;
    public String udpMapping;
    public String udpFiltering;
    public Integer udpNatMax;
    public Boolean onDemand;
    public String remoteDNS;
    public String finalMask;

    @Override
    public void initializeDefaultValues() {
        super.initializeDefaultValues();
        if (localAddress == null) localAddress = "";
        if (privateKey == null) privateKey = "";
        if (peerPublicKey == null) peerPublicKey = "";
        if (peerPreSharedKey == null) peerPreSharedKey = "";
        if (mtu == null) mtu = 1420;
        if (reserved == null) reserved = "";
        if (listenPort == null) listenPort = 0;
        if (persistentKeepaliveInterval == null) persistentKeepaliveInterval = 0;
        if (udpTimeout == null) udpTimeout = "";
        if (udpMapping == null) udpMapping = "";
        if (udpFiltering == null) udpFiltering = "";
        if (udpNatMax == null) udpNatMax = 0;
        if (onDemand == null) onDemand = false;
        if (remoteDNS == null) remoteDNS = "";
        if (finalMask == null) finalMask = "";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(5);
        super.serialize(output);
        output.writeString(localAddress);
        output.writeString(privateKey);
        output.writeString(peerPublicKey);
        output.writeString(peerPreSharedKey);
        output.writeInt(mtu);
        output.writeString(reserved);
        output.writeInt(listenPort);
        output.writeInt(persistentKeepaliveInterval);
        output.writeString(udpTimeout);
        output.writeString(udpMapping);
        output.writeString(udpFiltering);
        output.writeInt(udpNatMax);
        output.writeBoolean(onDemand);
        output.writeString(remoteDNS);
        output.writeString(finalMask);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        localAddress = input.readString();
        privateKey = input.readString();
        peerPublicKey = input.readString();
        peerPreSharedKey = input.readString();
        mtu = input.readInt();
        reserved = input.readString();
        if (version >= 3) {
            listenPort = input.readInt();
            persistentKeepaliveInterval = input.readInt();
        }
        if (version >= 4) {
            udpTimeout = input.readString();
            udpMapping = input.readString();
            udpFiltering = input.readString();
            udpNatMax = input.readInt();
            onDemand = input.readBoolean();
        }
        if (version >= 5) {
            remoteDNS = input.readString();
            finalMask = input.readString();
        }
    }

    @Override
    public boolean canTCPing() {
        return false;
    }

    @NotNull
    @Override
    public WireGuardBean clone() {
        return KryoConverters.deserialize(new WireGuardBean(), KryoConverters.serialize(this));
    }

    public static final Creator<WireGuardBean> CREATOR = new CREATOR<WireGuardBean>() {
        @NonNull
        @Override
        public WireGuardBean newInstance() {
            return new WireGuardBean();
        }

        @Override
        public WireGuardBean[] newArray(int size) {
            return new WireGuardBean[size];
        }
    };
}
