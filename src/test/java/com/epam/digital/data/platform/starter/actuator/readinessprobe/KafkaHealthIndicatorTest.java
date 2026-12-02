/*
 * Copyright 2021 EPAM Systems.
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaHealthIndicatorTest {

  @Mock
  private KafkaTemplate<String, String> kafkaTemplate;

  private KafkaHealthIndicator kafkaHealthIndicator;
  private CompletableFuture<SendResult<String, String>> future;

  @BeforeEach
  void setUp() {
    kafkaHealthIndicator = new KafkaHealthIndicator(kafkaTemplate);
  }

  @Test
  void shouldReturnUpStatusWhenKafkaMessageSentAndGotBack() {
    future = CompletableFuture.completedFuture(new SendResult<>(null, null));
    when(kafkaTemplate.send(any(), any())).thenReturn(future);

    Health health = kafkaHealthIndicator.health();

    assertThat(health.getStatus()).isEqualTo(Status.UP);
  }

  @Test
  void shouldReturnDownStatusWhenKafkaResultedInException() {
    future = CompletableFuture.failedFuture(new RuntimeException());
    when(kafkaTemplate.send(any(), any())).thenReturn(future);

    var health = kafkaHealthIndicator.health();

    assertThat(health.getStatus()).isEqualTo(Status.DOWN);
  }
}
