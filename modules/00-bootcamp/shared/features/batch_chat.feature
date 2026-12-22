Feature: Concurrent batch chat with retries
  As an engineer running evaluations
  I want to send many prompts concurrently with automatic retries
  So that transient provider failures do not break a whole experiment

  # The fake provider simulates failures:
  #   "flaky: ..." fails on the first call and succeeds on the retry
  #   "fail: ..."  always fails with a transient error

  Scenario: Every prompt is answered, in the original order
    When I send a batch of chat messages with concurrency 2:
      | message |
      | alpha   |
      | beta    |
      | gamma   |
    Then the batch results are:
      | index | status | reply       | attempts |
      | 0     | ok     | Echo: alpha | 1        |
      | 1     | ok     | Echo: beta  | 1        |
      | 2     | ok     | Echo: gamma | 1        |

  Scenario: A transient failure is retried and then succeeds
    When I send a batch of chat messages with concurrency 1:
      | message      |
      | flaky: hello |
    Then the batch results are:
      | index | status | reply              | attempts |
      | 0     | ok     | Echo: flaky: hello | 2        |

  Scenario: A persistent failure is reported without failing the whole batch
    When I send a batch of chat messages with concurrency 2:
      | message    |
      | fail: boom |
      | still fine |
    Then the batch results are:
      | index | status | reply            | attempts |
      | 0     | failed |                  | 3        |
      | 1     | ok     | Echo: still fine | 1        |
