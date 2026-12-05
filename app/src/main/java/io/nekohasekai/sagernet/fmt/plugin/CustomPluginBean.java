package io.nekohasekai.sagernet.fmt.plugin;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;

public class CustomPluginBean extends AbstractBean {

    public static final String DEFAULT_CONFIG_FILE_NAME = "config.json";

    public String pluginId;
    public String executablePath;
    public String commandArgs;
    public String configFileName;
    public String config;
    public String environment;
    public Boolean supportProtect;

    @Override
    public void initializeDefaultValues() {
        if (serverAddress == null) serverAddress = "";
        if (serverPort == null) serverPort = 0;
        super.initializeDefaultValues();
        if (pluginId == null) pluginId = "";
        if (executablePath == null) executablePath = "";
        if (commandArgs == null) commandArgs = "";
        if (configFileName == null || configFileName.trim().isEmpty()) {
            configFileName = DEFAULT_CONFIG_FILE_NAME;
        }
        if (config == null) config = "";
        if (environment == null) environment = "";
        if (supportProtect == null) supportProtect = false;
    }

    @Override
    public boolean canMapping() {
        return serverAddress != null && !serverAddress.isEmpty() && serverPort != null && serverPort >= 1 && serverPort <= 65535;
    }

    @Override
    public boolean canTCPing() {
        return canMapping();
    }

    @Override
    public String displayAddress() {
        if (canMapping()) {
            return super.displayAddress();
        }
        if (pluginId != null && !pluginId.isEmpty()) {
            return pluginId;
        }
        return "Custom Plugin";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(0);
        super.serialize(output);
        output.writeString(pluginId);
        output.writeString(executablePath);
        output.writeString(commandArgs);
        output.writeString(configFileName);
        output.writeString(config);
        output.writeString(environment);
        output.writeBoolean(supportProtect);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        pluginId = input.readString();
        executablePath = input.readString();
        commandArgs = input.readString();
        configFileName = input.readString();
        config = input.readString();
        environment = input.readString();
        supportProtect = input.readBoolean();
    }

    @NotNull
    @Override
    public CustomPluginBean clone() {
        return KryoConverters.deserialize(new CustomPluginBean(), KryoConverters.serialize(this));
    }

    public static final Creator<CustomPluginBean> CREATOR = new CREATOR<CustomPluginBean>() {
        @NonNull
        @Override
        public CustomPluginBean newInstance() {
            return new CustomPluginBean();
        }

        @Override
        public CustomPluginBean[] newArray(int size) {
            return new CustomPluginBean[size];
        }
    };
}
