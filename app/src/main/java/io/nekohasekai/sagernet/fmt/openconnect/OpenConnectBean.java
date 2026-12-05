package io.nekohasekai.sagernet.fmt.openconnect;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;

public class OpenConnectBean extends AbstractBean {

    public String server;
    public String flavor;
    public String username;
    public String password;
    public String authGroup;
    public String reportedOS;
    public String userAgent;
    public Boolean allowInsecureCrypto;
    public Boolean tlsInsecure;
    public String tlsServerName;
    public String tlsPeerFingerprint;
    public String certificateAuthority;
    public String clientCertificate;
    public String clientKey;
    public String clientKeyPassword;
    public String localHostname;
    public String mcaCertificate;
    public String mcaKey;
    public String mcaKeyPassword;
    public String cookie;
    public String clientVersion;
    public String tokenMode;
    public String tokenSecret;
    public String tokenPin;
    public String tokenDeviceId;
    public String mobilePlatformVersion;
    public String mobileDeviceType;
    public String mobileDeviceUniqueId;
    public String csdWrapperPath;
    public String hipWrapperPath;
    public String tnccWrapperPath;
    public String fortinetHostCheck;
    public Boolean noUdp;
    public Integer dtlsLocalPort;
    public Boolean compressionDisabled;
    public String compressionMode;
    public Boolean ipv6Disabled;
    public Boolean httpKeepAliveDisabled;
    public Boolean xmlPostDisabled;
    public Boolean externalAuthDisabled;
    public Boolean passwordAuthenticationDisabled;
    public Boolean tcpKeepAliveEnabled;
    public Boolean pfs;
    public Integer mtu;
    public Integer baseMtu;
    public String dpdInterval;
    public String reconnectTimeout;
    public String trojanInterval;
    public Integer queueLength;
    public String udpTimeout;
    public String udpMapping;
    public String udpFiltering;
    public Integer udpNatMax;
    public Boolean onDemand;

    @Override
    public void initializeDefaultValues() {
        super.initializeDefaultValues();
        if (serverPort == null || serverPort == 0) serverPort = 443;
        if (server == null) server = "";
        if (flavor == null) flavor = "";
        if (username == null) username = "";
        if (password == null) password = "";
        if (authGroup == null) authGroup = "";
        if (reportedOS == null) reportedOS = "";
        if (userAgent == null) userAgent = "";
        if (allowInsecureCrypto == null) allowInsecureCrypto = false;
        if (tlsInsecure == null) tlsInsecure = false;
        if (tlsServerName == null) tlsServerName = "";
        if (tlsPeerFingerprint == null) tlsPeerFingerprint = "";
        if (certificateAuthority == null) certificateAuthority = "";
        if (clientCertificate == null) clientCertificate = "";
        if (clientKey == null) clientKey = "";
        if (clientKeyPassword == null) clientKeyPassword = "";
        if (localHostname == null) localHostname = "";
        if (mcaCertificate == null) mcaCertificate = "";
        if (mcaKey == null) mcaKey = "";
        if (mcaKeyPassword == null) mcaKeyPassword = "";
        if (cookie == null) cookie = "";
        if (clientVersion == null) clientVersion = "";
        if (tokenMode == null) tokenMode = "";
        if (tokenSecret == null) tokenSecret = "";
        if (tokenPin == null) tokenPin = "";
        if (tokenDeviceId == null) tokenDeviceId = "";
        if (mobilePlatformVersion == null) mobilePlatformVersion = "";
        if (mobileDeviceType == null) mobileDeviceType = "";
        if (mobileDeviceUniqueId == null) mobileDeviceUniqueId = "";
        if (csdWrapperPath == null) csdWrapperPath = "";
        if (hipWrapperPath == null) hipWrapperPath = "";
        if (tnccWrapperPath == null) tnccWrapperPath = "";
        if (fortinetHostCheck == null) fortinetHostCheck = "";
        if (noUdp == null) noUdp = false;
        if (dtlsLocalPort == null) dtlsLocalPort = 0;
        if (compressionDisabled == null) compressionDisabled = false;
        if (compressionMode == null) compressionMode = "";
        if (ipv6Disabled == null) ipv6Disabled = false;
        if (httpKeepAliveDisabled == null) httpKeepAliveDisabled = false;
        if (xmlPostDisabled == null) xmlPostDisabled = false;
        if (externalAuthDisabled == null) externalAuthDisabled = false;
        if (passwordAuthenticationDisabled == null) passwordAuthenticationDisabled = false;
        if (tcpKeepAliveEnabled == null) tcpKeepAliveEnabled = false;
        if (pfs == null) pfs = false;
        if (mtu == null) mtu = 0;
        if (baseMtu == null) baseMtu = 0;
        if (dpdInterval == null) dpdInterval = "";
        if (reconnectTimeout == null) reconnectTimeout = "";
        if (trojanInterval == null) trojanInterval = "";
        if (queueLength == null) queueLength = 0;
        if (udpTimeout == null) udpTimeout = "";
        if (udpMapping == null) udpMapping = "";
        if (udpFiltering == null) udpFiltering = "";
        if (udpNatMax == null) udpNatMax = 0;
        if (onDemand == null) onDemand = false;
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(2);
        super.serialize(output);
        output.writeString(server);
        output.writeString(flavor);
        output.writeString(username);
        output.writeString(password);
        output.writeString(authGroup);
        output.writeString(reportedOS);
        output.writeString(userAgent);
        output.writeBoolean(allowInsecureCrypto);
        output.writeBoolean(tlsInsecure);
        output.writeString(tlsServerName);
        output.writeString(tlsPeerFingerprint);
        output.writeString(certificateAuthority);
        output.writeString(clientCertificate);
        output.writeString(clientKey);
        output.writeString(clientKeyPassword);
        output.writeString(localHostname);
        output.writeString(mcaCertificate);
        output.writeString(mcaKey);
        output.writeString(mcaKeyPassword);
        output.writeString(cookie);
        output.writeString(clientVersion);
        output.writeString(tokenMode);
        output.writeString(tokenSecret);
        output.writeString(tokenPin);
        output.writeString(tokenDeviceId);
        output.writeString(mobilePlatformVersion);
        output.writeString(mobileDeviceType);
        output.writeString(mobileDeviceUniqueId);
        output.writeString(csdWrapperPath);
        output.writeString(hipWrapperPath);
        output.writeString(tnccWrapperPath);
        output.writeString(fortinetHostCheck);
        output.writeBoolean(noUdp);
        output.writeInt(dtlsLocalPort);
        output.writeBoolean(compressionDisabled);
        output.writeString(compressionMode);
        output.writeBoolean(ipv6Disabled);
        output.writeBoolean(httpKeepAliveDisabled);
        output.writeBoolean(xmlPostDisabled);
        output.writeBoolean(externalAuthDisabled);
        output.writeBoolean(passwordAuthenticationDisabled);
        output.writeBoolean(tcpKeepAliveEnabled);
        output.writeBoolean(pfs);
        output.writeInt(mtu);
        output.writeInt(baseMtu);
        output.writeString(dpdInterval);
        output.writeString(reconnectTimeout);
        output.writeString(trojanInterval);
        output.writeInt(queueLength);
        output.writeString(udpTimeout);
        output.writeString(udpMapping);
        output.writeString(udpFiltering);
        output.writeInt(udpNatMax);
        output.writeBoolean(onDemand);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        server = input.readString();
        flavor = input.readString();
        username = input.readString();
        password = input.readString();
        authGroup = input.readString();
        reportedOS = input.readString();
        userAgent = input.readString();
        allowInsecureCrypto = input.readBoolean();
        tlsInsecure = input.readBoolean();
        tlsServerName = input.readString();
        tlsPeerFingerprint = input.readString();
        certificateAuthority = input.readString();
        clientCertificate = input.readString();
        clientKey = input.readString();
        clientKeyPassword = input.readString();
        if (version >= 1) {
            localHostname = input.readString();
            mcaCertificate = input.readString();
            mcaKey = input.readString();
            mcaKeyPassword = input.readString();
        }
        if (version >= 2) {
            cookie = input.readString();
            clientVersion = input.readString();
            tokenMode = input.readString();
            tokenSecret = input.readString();
            tokenPin = input.readString();
            tokenDeviceId = input.readString();
            mobilePlatformVersion = input.readString();
            mobileDeviceType = input.readString();
            mobileDeviceUniqueId = input.readString();
            csdWrapperPath = input.readString();
            hipWrapperPath = input.readString();
            tnccWrapperPath = input.readString();
            fortinetHostCheck = input.readString();
            noUdp = input.readBoolean();
            dtlsLocalPort = input.readInt();
            compressionDisabled = input.readBoolean();
            compressionMode = input.readString();
            ipv6Disabled = input.readBoolean();
            httpKeepAliveDisabled = input.readBoolean();
            xmlPostDisabled = input.readBoolean();
            externalAuthDisabled = input.readBoolean();
            passwordAuthenticationDisabled = input.readBoolean();
            tcpKeepAliveEnabled = input.readBoolean();
            pfs = input.readBoolean();
            mtu = input.readInt();
            baseMtu = input.readInt();
            dpdInterval = input.readString();
            reconnectTimeout = input.readString();
            trojanInterval = input.readString();
            queueLength = input.readInt();
            udpTimeout = input.readString();
            udpMapping = input.readString();
            udpFiltering = input.readString();
            udpNatMax = input.readInt();
            onDemand = input.readBoolean();
        }
    }

    @Override
    public String displayAddress() {
        if (server != null && !server.isEmpty()) return server;
        return super.displayAddress();
    }

    @NotNull
    @Override
    public OpenConnectBean clone() {
        return KryoConverters.deserialize(new OpenConnectBean(), KryoConverters.serialize(this));
    }

    public static final Creator<OpenConnectBean> CREATOR = new CREATOR<OpenConnectBean>() {
        @NonNull
        @Override
        public OpenConnectBean newInstance() {
            return new OpenConnectBean();
        }

        @Override
        public OpenConnectBean[] newArray(int size) {
            return new OpenConnectBean[size];
        }
    };
}
