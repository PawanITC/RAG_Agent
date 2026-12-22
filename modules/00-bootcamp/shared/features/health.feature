@smoke
Feature: Service health
  As a platform operator
  I want every service to report its health
  So that Docker and orchestrators only route traffic to healthy instances

  Scenario: A running service reports that it is up
    When I check the service health
    Then the service reports status "UP"
    And the response carries a request id
