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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class UrlAvailabilityCheckerTest {

  @Mock
  private RestClient restClient;
  @InjectMocks
  private UrlAvailabilityChecker urlAvailabilityChecker;

  @Mock
  private RestClient.ResponseSpec responseSpec;

  @BeforeEach
  void setUp() {
    var get = Mockito.mock(RestClient.RequestHeadersUriSpec.class);
    doReturn(get).when(restClient).get();

    doReturn(get).when(get).uri("stub");

    doReturn(responseSpec).when(get).retrieve();
    doReturn(responseSpec).when(responseSpec).onStatus(any(), any());
  }

  @Test
  void shouldReturnNoServicesIfAllRequestsSuccessful() {
    doReturn(successfulResponse()).when(responseSpec).toBodilessEntity();

    var result = urlAvailabilityChecker.getDownServices(Set.of("stub"));

    assertThat(result).isEmpty();
  }

  @Test
  void shouldReturnServicesHostnameIfRequestUnsuccessful() {
    doReturn(unsuccessfulResponse()).when(responseSpec).toBodilessEntity();

    var result = urlAvailabilityChecker.getDownServices(Set.of("stub"));

    assertThat(result).hasSize(1)
        .contains("stub");
  }

  @Test
  void shouldReturnServicesHostnameIfRequestUnsuccessfulIoException() {
    doThrow(new ResourceAccessException("", new IOException())).when(responseSpec).toBodilessEntity();

    var result = urlAvailabilityChecker.getDownServices(Set.of("stub"));

    assertThat(result).hasSize(1)
        .contains("stub");
  }

  private ResponseEntity<String> successfulResponse() {
    return new ResponseEntity<>(HttpStatus.OK);
  }

  private ResponseEntity<String> unsuccessfulResponse() {
    return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
  }
}
