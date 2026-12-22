Feature: Bootstrap confidence intervals
  As a researcher
  I want a confidence interval for every evaluation score
  So that I never report a metric without its uncertainty

  Scenario: The interval brackets the sample mean
    When I request a 95% bootstrap confidence interval for "0.62,0.71,0.58,0.66,0.74,0.69,0.61,0.70"
    Then the reported mean is approximately 0.66375
    And the interval contains the mean
    And the interval lies within the range of the data

  Scenario: Constant data has a zero-width interval
    When I request a 95% bootstrap confidence interval for "0.5,0.5,0.5,0.5"
    Then the interval bounds are both 0.5

  Scenario: A single observation is not enough
    When I request a 95% bootstrap confidence interval for "0.9"
    Then the request is rejected as invalid
