package com.divnectar.createblockchain.platform;

import java.util.ServiceLoader;

public class PlatformHelper {

    private static final IPlatformHelper INSTANCE =
            ServiceLoader.load(IPlatformHelper.class).findFirst()
                    .orElseThrow(() -> new RuntimeException(
                            "No IPlatformHelper implementation found! Is the platform module on the classpath?"));

    public static IPlatformHelper get() {
        return INSTANCE;
    }
}
