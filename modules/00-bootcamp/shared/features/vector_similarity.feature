Feature: Vector similarity
  As a retrieval engineer
  I want to compare embedding vectors with standard metrics
  So that I understand how semantic search ranks documents

  Scenario Outline: Computing <metric> for two vectors
    When I compare vectors "<a>" and "<b>" using "<metric>"
    Then the similarity value is approximately <value>

    Examples: Cosine similarity depends only on direction
      | a     | b     | metric | value |
      | 1,0   | 0,1   | cosine | 0.0   |
      | 1,2,3 | 2,4,6 | cosine | 1.0   |
      | 1,0   | -1,0  | cosine | -1.0  |

    Examples: Dot product and Euclidean distance also depend on length
      | a     | b     | metric    | value |
      | 1,2,3 | 4,5,6 | dot       | 32.0  |
      | 0,0   | 3,4   | euclidean | 5.0   |

  Scenario: Vectors with different dimensions cannot be compared
    When I compare vectors "1,2" and "1,2,3" using "cosine"
    Then the request is rejected as invalid

  Scenario: Cosine similarity is undefined for a zero vector
    When I compare vectors "0,0" and "1,1" using "cosine"
    Then the request is rejected as invalid
