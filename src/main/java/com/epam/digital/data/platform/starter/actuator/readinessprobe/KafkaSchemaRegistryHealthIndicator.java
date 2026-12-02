/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform.starter.actuator.readinessprobe;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;

public class KafkaSchemaRegistryHealthIndicator implements HealthIndicator {

  private static final String SCHEMA_REGISTRY_DOWN = "SCHEMA_REGISTRY_DOWN";
  private static final int CONNECT_TIMEOUT_MS = 2000;

  private final Logger log = LoggerFactory.getLogger(KafkaSchemaRegistryHealthIndicator.class);
  private final List<String> schemaRegistryUrls;

  public KafkaSchemaRegistryHealthIndicator(String schemaRegistryUrl) {
    this.schemaRegistryUrls = Arrays.stream(schemaRegistryUrl.split(","))
        .map(String::trim)
        .filter(url -> !url.isEmpty())
        .collect(Collectors.toList());
  }

  @Override
  public Health health() {
    if (schemaRegistryUrls.stream().anyMatch(this::isReachable)) {
      return Health.up().build();
    }

    log.error("Schema Registry is unreachable at any of {}", schemaRegistryUrls);
    return Health.down()
        .withDetail(SCHEMA_REGISTRY_DOWN, schemaRegistryUrls)
        .build();
  }

  private boolean isReachable(String url) {
    var uri = URI.create(url);
    try (var socket = new Socket()) {
      socket.connect(new InetSocketAddress(uri.getHost(), uri.getPort()), CONNECT_TIMEOUT_MS);
      return true;
    } catch (IOException ex) {
      log.trace("Schema Registry endpoint {} is unreachable", url, ex);
      return false;
    }
  }
}
