package com.argus.domain.port;

import com.argus.domain.model.ProxyConfig;

import java.util.Optional;

public interface ProxyProvider {

    Optional<ProxyConfig> next();
}
