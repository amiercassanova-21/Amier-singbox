package io.nekohasekai.sagernet.fmt.internal;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import io.nekohasekai.sagernet.ConstantsKt;
import io.nekohasekai.sagernet.fmt.KryoConverters;
import moe.matsuri.nb4a.utils.JavaUtil;

public class ProxySetBean extends InternalBean {

    public static final int MANAGEMENT_SELECTOR = 0;
    public static final int MANAGEMENT_URLTEST = 1;
    public static final int MANAGEMENT_BALANCER = 2;

    public static final int TYPE_LIST = 0;
    public static final int TYPE_GROUP = 1;

    public Integer management;
    public Integer type;
    public List<Long> proxies;
    public Long groupId;
    public String groupFilterNotRegex;

    public Boolean interruptExistConnections;

    public String testURL;
    public String interval;
    public String testIdleTimeout;
    public Integer testTolerance;

    @Override
    public String displayName() {
        if (JavaUtil.isNotBlank(name)) {
            return name;
        }
        int hash = Math.abs(hashCode());
        if (management != null && management == MANAGEMENT_URLTEST) {
            return "URLTest " + hash;
        }
        if (management != null && management == MANAGEMENT_BALANCER) {
            return "Balancer " + hash;
        }
        return "Selector " + hash;
    }

    public String displayType() {
        if (management != null && management == MANAGEMENT_URLTEST) {
            return "URLTest";
        }
        if (management != null && management == MANAGEMENT_BALANCER) {
            return "Balancer";
        }
        return "Selector";
    }

    @Override
    public void initializeDefaultValues() {
        super.initializeDefaultValues();
        if (name == null) name = "";
        if (management == null || (management != MANAGEMENT_SELECTOR && management != MANAGEMENT_URLTEST && management != MANAGEMENT_BALANCER)) {
            management = MANAGEMENT_SELECTOR;
        }
        if (type == null || (type != TYPE_LIST && type != TYPE_GROUP)) {
            type = TYPE_LIST;
        }
        if (proxies == null) proxies = new ArrayList<>();
        if (groupId == null) groupId = 0L;
        if (groupFilterNotRegex == null) groupFilterNotRegex = "";
        if (interruptExistConnections == null) interruptExistConnections = false;
        if (testURL == null || testURL.isEmpty()) testURL = ConstantsKt.CONNECTION_TEST_URL;
        if (interval == null || interval.isEmpty()) interval = "3m";
        if (testIdleTimeout == null || testIdleTimeout.isEmpty()) testIdleTimeout = "3m";
        if (testTolerance == null || testTolerance < 0) testTolerance = 50;
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(0);
        output.writeInt(management);
        output.writeInt(type);
        output.writeBoolean(interruptExistConnections);
        output.writeString(testURL);
        output.writeString(interval);
        output.writeString(testIdleTimeout);
        output.writeInt(testTolerance);
        output.writeInt(proxies.size());
        for (Long proxy : proxies) {
            output.writeLong(proxy);
        }
        output.writeLong(groupId);
        output.writeString(groupFilterNotRegex);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        input.readInt(); // version
        management = input.readInt();
        type = input.readInt();
        interruptExistConnections = input.readBoolean();
        testURL = input.readString();
        interval = input.readString();
        testIdleTimeout = input.readString();
        testTolerance = input.readInt();
        int len = input.readInt();
        proxies = new ArrayList<>();
        for (int i = 0; i < len; i++) {
            proxies.add(input.readLong());
        }
        groupId = input.readLong();
        groupFilterNotRegex = input.readString();
    }

    @NotNull
    @Override
    public ProxySetBean clone() {
        return KryoConverters.deserialize(new ProxySetBean(), KryoConverters.serialize(this));
    }

    public static final Creator<ProxySetBean> CREATOR = new CREATOR<ProxySetBean>() {
        @NonNull
        @Override
        public ProxySetBean newInstance() {
            return new ProxySetBean();
        }

        @Override
        public ProxySetBean[] newArray(int size) {
            return new ProxySetBean[size];
        }
    };
}
