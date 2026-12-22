Feature: Chat with a language model
  As a course student
  I want to talk to an LLM through my own service API
  So that application code never depends on one specific model vendor

  # Acceptance tests run against the deterministic "fake" provider, which
  # replies with "Echo: <message>". Live-model tests are tagged separately.

  @smoke
  Scenario: A chat message gets a reply
    When I send the chat message "What is retrieval-augmented generation?"
    Then the reply is "Echo: What is retrieval-augmented generation?"
    And the reply comes from provider "fake"

  Scenario: A streamed reply arrives in several chunks
    When I stream the chat message "Tell me about vectors"
    Then I receive more than 1 chunk
    And the chunks join to "Echo: Tell me about vectors"

  Scenario: An empty message is rejected
    When I send an empty chat message
    Then the request is rejected as invalid
