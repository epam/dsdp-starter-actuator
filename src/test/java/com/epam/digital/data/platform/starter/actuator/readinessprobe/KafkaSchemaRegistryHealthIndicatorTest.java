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

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.ServerSocket;

import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Status;

class KafkaSchemaRegistryHealthIndicatorTest {

  @Test
  void shouldReportUpStatusWhenPortIsOpen() throws IOException {
    try (var serverSocket = new ServerSocket(0)) {
      var health = new KafkaSchemaRegistryHealthIndicator(
          "https://localhost:" + serverSocket.getLocalPort()).health();

      assertThat(health.getStatus()).isEqualTo(Status.UP);
    }
  }

  @Test
  void shouldReportDownStatusWhenPortIsClosed() throws IOException {
    var health = new KafkaSchemaRegistryHealthIndicator(
        "https://localhost:" + findClosedPort()).health();

    assertThat(health.getStatus()).isEqualTo(Status.DOWN);
    assertThat(health.getDetails()).containsKey("SCHEMA_REGISTRY_DOWN");
  }

  @Test
  void shouldReportUpStatusWhenAnyUrlInCommaSeparatedListIsOpen() throws IOException {
    try (var serverSocket = new ServerSocket(0)) {
      var url = "https://localhost:" + findClosedPort()
          + ",https://localhost:" + serverSocket.getLocalPort();

      var health = new KafkaSchemaRegistryHealthIndicator(url).health();

      assertThat(health.getStatus()).isEqualTo(Status.UP);
    }
  }

  @Test
  void shouldReportDownStatusWhenNoUrlInCommaSeparatedListIsOpen() throws IOException {
    var url = "https://localhost:" + findClosedPort() + " , https://localhost:" + findClosedPort();

    var health = new KafkaSchemaRegistryHealthIndicator(url).health();

    assertThat(health.getStatus()).isEqualTo(Status.DOWN);
    assertThat(health.getDetails()).containsKey("SCHEMA_REGISTRY_DOWN");
  }

  private int findClosedPort() throws IOException {
    try (var serverSocket = new ServerSocket(0)) {
      return serverSocket.getLocalPort();
    }
  }
}
