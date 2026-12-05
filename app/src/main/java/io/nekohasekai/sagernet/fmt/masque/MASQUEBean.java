package io.nekohasekai.sagernet.fmt.masque;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;

public class MASQUEBean extends AbstractBean {

    public String username;
    public String password;
    public String path;
    public Integer httpVersion;
    public Boolean disableVersionFallback;
    public Integer mtu;
    public Boolean enableTLS;
    public String sni;
    public Boolean allowInsecure;
    public Boolean disableSNI;
    public String alpn;
    public String certificates;
    public String utlsFingerprint;
    public String echConfig;
    public String headers;
    public String certPublicKeySha256;
    public String clientCert;
    public String clientKey;
    public Boolean enableECH;
    public String echQueryServerName;
    public Boolean tlsFragment;
    public String tlsFragmentFallbackDelay;
    public Boolean tlsRecordFragment;
    public String tlsSpoof;
    public String tlsSpoofMethod;
    public String udpMapping;
    public String udpFiltering;
    public Integer udpNatMax;
    public Boolean onDemand;
    public String requestHost;
    public String remoteDNS;
    public String localAddress;
    public String warpPrivateKey;
    public String warpPublicKey;
    public String finalMask;
    public String certificateSha256;
    public String verifyPeerCertByName;

    @Override
    public void initializeDefaultValues() {
        super.initializeDefaultValues();
        if (serverPort == null || serverPort == 0) serverPort = 443;
        if (username == null) username = "";
        if (password == null) password = "";
        if (path == null) path = "";
        if (httpVersion == null) httpVersion = 3;
        if (disableVersionFallback == null) disableVersionFallback = false;
        if (mtu == null || mtu == 0) mtu = 1280;
        if (enableTLS == null) enableTLS = true;
        if (sni == null) sni = "";
        if (allowInsecure == null) allowInsecure = false;
        if (disableSNI == null) disableSNI = false;
        if (alpn == null) alpn = "";
        if (certificates == null) certificates = "";
        if (utlsFingerprint == null) utlsFingerprint = "";
        if (echConfig == null) echConfig = "";
        if (headers == null) headers = "";
        if (certPublicKeySha256 == null) certPublicKeySha256 = "";
        if (clientCert == null) clientCert = "";
        if (clientKey == null) clientKey = "";
        if (enableECH == null) enableECH = false;
        if (echQueryServerName == null) echQueryServerName = "";
        if (tlsFragment == null) tlsFragment = false;
        if (tlsFragmentFallbackDelay == null) tlsFragmentFallbackDelay = "";
        if (tlsRecordFragment == null) tlsRecordFragment = false;
        if (tlsSpoof == null) tlsSpoof = "";
        if (tlsSpoofMethod == null) tlsSpoofMethod = "";
        if (udpMapping == null) udpMapping = "";
        if (udpFiltering == null) udpFiltering = "";
        if (udpNatMax == null) udpNatMax = 0;
        if (onDemand == null) onDemand = false;
        if (requestHost == null) requestHost = "";
        if (remoteDNS == null) remoteDNS = "";
        if (localAddress == null) localAddress = "";
        if (warpPrivateKey == null) warpPrivateKey = "";
        if (warpPublicKey == null) warpPublicKey = "";
        if (finalMask == null) finalMask = "";
        if (certificateSha256 == null) certificateSha256 = "";
        if (verifyPeerCertByName == null) verifyPeerCertByName = "";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(4);
        super.serialize(output);
        output.writeString(username);
        output.writeString(password);
        output.writeString(path);
        output.writeInt(httpVersion);
        output.writeBoolean(disableVersionFallback);
        output.writeInt(mtu);
        output.writeBoolean(enableTLS);
        output.writeString(sni);
        output.writeBoolean(allowInsecure);
        output.writeBoolean(disableSNI);
        output.writeString(alpn);
        output.writeString(certificates);
        output.writeString(utlsFingerprint);
        output.writeString(echConfig);
        output.writeString(headers);
        output.writeString(certPublicKeySha256);
        output.writeString(clientCert);
        output.writeString(clientKey);
        output.writeBoolean(enableECH);
        output.writeString(echQueryServerName);
        output.writeBoolean(tlsFragment);
        output.writeString(tlsFragmentFallbackDelay);
        output.writeBoolean(tlsRecordFragment);
        output.writeString(tlsSpoof);
        output.writeString(tlsSpoofMethod);
        output.writeString(udpMapping);
        output.writeString(udpFiltering);
        output.writeInt(udpNatMax);
        output.writeBoolean(onDemand);
        output.writeString(requestHost);
        output.writeString(remoteDNS);
        output.writeString(localAddress);
        output.writeString(warpPrivateKey);
        output.writeString(warpPublicKey);
        output.writeString(finalMask);
        output.writeString(certificateSha256);
        output.writeString(verifyPeerCertByName);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        username = input.readString();
        password = input.readString();
        path = input.readString();
        httpVersion = input.readInt();
        disableVersionFallback = input.readBoolean();
        mtu = input.readInt();
        enableTLS = input.readBoolean();
        sni = input.readString();
        allowInsecure = input.readBoolean();
        disableSNI = input.readBoolean();
        alpn = input.readString();
        certificates = input.readString();
        utlsFingerprint = input.readString();
        echConfig = input.readString();
        if (version >= 1) {
            headers = input.readString();
            certPublicKeySha256 = input.readString();
            clientCert = input.readString();
            clientKey = input.readString();
            enableECH = input.readBoolean();
            echQueryServerName = input.readString();
            tlsFragment = input.readBoolean();
            tlsFragmentFallbackDelay = input.readString();
            tlsRecordFragment = input.readBoolean();
            tlsSpoof = input.readString();
            tlsSpoofMethod = input.readString();
        }
        if (version >= 2) {
            udpMapping = input.readString();
            udpFiltering = input.readString();
            udpNatMax = input.readInt();
            onDemand = input.readBoolean();
        }
        if (version >= 3) {
            requestHost = input.readString();
            remoteDNS = input.readString();
            localAddress = input.readString();
            warpPrivateKey = input.readString();
            warpPublicKey = input.readString();
            finalMask = input.readString();
        }
        if (version >= 4) {
            certificateSha256 = input.readString();
            verifyPeerCertByName = input.readString();
        }
    }

    @NotNull
    @Override
    public MASQUEBean clone() {
        return KryoConverters.deserialize(new MASQUEBean(), KryoConverters.serialize(this));
    }

    public static final Creator<MASQUEBean> CREATOR = new CREATOR<MASQUEBean>() {
        @NonNull
        @Override
        public MASQUEBean newInstance() {
            return new MASQUEBean();
        }

        @Override
        public MASQUEBean[] newArray(int size) {
            return new MASQUEBean[size];
        }
    };
}
