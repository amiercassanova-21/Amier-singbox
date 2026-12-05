package io.nekohasekai.sagernet.fmt.shadowquic;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;

public class ShadowQUICBean extends AbstractBean {

    public static final int SUB_PROTOCOL_SHADOW_QUIC = 0;
    public static final int SUB_PROTOCOL_SUNNY_QUIC = 1;
    public static final String CONGESTION_CONTROL_BRUTAL = "brutal";

    public Integer subProtocol;
    public String username;
    public String password;
    public String sni;
    public String alpn;
    public Integer initialMTU;
    public Integer minimumMTU;
    public String congestionControl;
    public Boolean zeroRTT;
    public Boolean udpOverStream;
    public Boolean gso;
    public Integer keepAliveInterval;
    public Boolean mtuDiscovery;
    public Boolean blackholeDetection;
    public String hopInterval;
    public String hopIntervalJitter;

    // SunnyQUIC
    public String extraPaths;
    public Integer maxPaths;
    public String certificates;

    @Override
    public void initializeDefaultValues() {
        if (serverPort == null || serverPort == 0) serverPort = 443;
        super.initializeDefaultValues();
        if (subProtocol == null) subProtocol = SUB_PROTOCOL_SHADOW_QUIC;
        if (username == null) username = "";
        if (password == null) password = "";
        if (sni == null) sni = "";
        if (alpn == null) alpn = "h3";
        if (initialMTU == null || initialMTU == 0) initialMTU = 1300;
        if (minimumMTU == null || minimumMTU == 0) minimumMTU = 1290;
        if (congestionControl == null || congestionControl.isEmpty()) congestionControl = "bbr";
        if (zeroRTT == null) zeroRTT = false;
        if (udpOverStream == null) udpOverStream = false;
        if (gso == null) gso = false;
        if (keepAliveInterval == null) keepAliveInterval = 0;
        if (mtuDiscovery == null) mtuDiscovery = false;
        if (blackholeDetection == null) blackholeDetection = false;
        if (hopInterval == null) hopInterval = "";
        if (hopIntervalJitter == null) hopIntervalJitter = "";
        if (extraPaths == null) extraPaths = "";
        if (maxPaths == null) maxPaths = 0;
        if (certificates == null) certificates = "";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(0);
        super.serialize(output);
        output.writeInt(subProtocol);
        output.writeString(username);
        output.writeString(password);
        output.writeString(sni);
        output.writeString(alpn);
        output.writeInt(initialMTU);
        output.writeInt(minimumMTU);
        output.writeString(congestionControl);
        output.writeBoolean(zeroRTT);
        output.writeBoolean(udpOverStream);
        output.writeBoolean(gso);
        output.writeInt(keepAliveInterval);
        output.writeBoolean(mtuDiscovery);
        output.writeBoolean(blackholeDetection);
        output.writeString(hopInterval);
        output.writeString(hopIntervalJitter);
        output.writeString(extraPaths);
        output.writeInt(maxPaths);
        output.writeString(certificates);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        subProtocol = input.readInt();
        username = input.readString();
        password = input.readString();
        sni = input.readString();
        alpn = input.readString();
        initialMTU = input.readInt();
        minimumMTU = input.readInt();
        congestionControl = input.readString();
        zeroRTT = input.readBoolean();
        udpOverStream = input.readBoolean();
        gso = input.readBoolean();
        keepAliveInterval = input.readInt();
        mtuDiscovery = input.readBoolean();
        blackholeDetection = input.readBoolean();
        hopInterval = input.readString();
        hopIntervalJitter = input.readString();
        extraPaths = input.readString();
        maxPaths = input.readInt();
        certificates = input.readString();
    }

    @NotNull
    @Override
    public ShadowQUICBean clone() {
        return KryoConverters.deserialize(new ShadowQUICBean(), KryoConverters.serialize(this));
    }

    public static final Creator<ShadowQUICBean> CREATOR = new CREATOR<ShadowQUICBean>() {
        @NonNull
        @Override
        public ShadowQUICBean newInstance() {
            return new ShadowQUICBean();
        }

        @Override
        public ShadowQUICBean[] newArray(int size) {
            return new ShadowQUICBean[size];
        }
    };
}
