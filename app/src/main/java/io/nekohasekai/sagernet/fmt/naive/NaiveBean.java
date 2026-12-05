package io.nekohasekai.sagernet.fmt.naive;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;

public class NaiveBean extends AbstractBean {

    /**
     * Available proto: https, quic.
     */
    public String proto;
    public String username;
    public String password;
    public String extraHeaders;
    public String sni;
    public String certificates;
    public Integer insecureConcurrency;

    // sing-box socks
    public Boolean sUoT;
    public Boolean noPostQuantum;
    public Integer idleTimeout;
    public Integer tunnelTimeout;
    public String quicCongestionControl;
    public String streamReceiveWindow;
    public String quicSessionReceiveWindow;

    @Override
    public void initializeDefaultValues() {
        if (serverPort == null) serverPort = 443;
        super.initializeDefaultValues();
        if (proto == null) proto = "https";
        if (username == null) username = "";
        if (password == null) password = "";
        if (extraHeaders == null) extraHeaders = "";
        if (certificates == null) certificates = "";
        if (sni == null) sni = "";
        if (insecureConcurrency == null) insecureConcurrency = 0;
        if (sUoT == null) sUoT = false;
        if (noPostQuantum == null) noPostQuantum = false;
        if (idleTimeout == null) idleTimeout = 0;
        if (tunnelTimeout == null) tunnelTimeout = 0;
        if (quicCongestionControl == null) quicCongestionControl = "";
        if (streamReceiveWindow == null) streamReceiveWindow = "";
        if (quicSessionReceiveWindow == null) quicSessionReceiveWindow = "";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(5);
        super.serialize(output);
        output.writeString(proto);
        output.writeString(username);
        output.writeString(password);
        // note: sequence is different from SagerNet,,,
        output.writeString(extraHeaders);
        output.writeString(certificates);
        output.writeString(sni);
        output.writeInt(insecureConcurrency);
        output.writeBoolean(sUoT);
        output.writeBoolean(noPostQuantum);
        output.writeInt(idleTimeout);
        output.writeInt(tunnelTimeout);
        output.writeString(quicCongestionControl);
        output.writeString(streamReceiveWindow);
        output.writeString(quicSessionReceiveWindow);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        proto = input.readString();
        username = input.readString();
        password = input.readString();
        extraHeaders = input.readString();
        if (version >= 2) {
            certificates = input.readString();
            sni = input.readString();
        }
        if (version >= 1) {
            insecureConcurrency = input.readInt();
        }
        if (version >= 3) {
            sUoT = input.readBoolean();
        }
        if (version >= 4) {
            noPostQuantum = input.readBoolean();
            idleTimeout = input.readInt();
            tunnelTimeout = input.readInt();
        }
        if (version >= 5) {
            quicCongestionControl = input.readString();
            streamReceiveWindow = input.readString();
            quicSessionReceiveWindow = input.readString();
        }
    }

    @NotNull
    @Override
    public NaiveBean clone() {
        return KryoConverters.deserialize(new NaiveBean(), KryoConverters.serialize(this));
    }

    public static final Creator<NaiveBean> CREATOR = new CREATOR<NaiveBean>() {
        @NonNull
        @Override
        public NaiveBean newInstance() {
            return new NaiveBean();
        }

        @Override
        public NaiveBean[] newArray(int size) {
            return new NaiveBean[size];
        }
    };
}
