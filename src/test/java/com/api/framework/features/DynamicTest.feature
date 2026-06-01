Feature: Dynamic API Testing

  Scenario Outline: Create User with Dynamic Data from Template
    Given set the URL 'baseUrl'
    And Set header 'Content-Type' and 'application/json'
    And Set header 'Accept' and '*/*'
    And I prepare payload from template "user.json" with data:
      | name | <nameValue> |
      | job  | <jobValue>  |
    When i send the 'POST' request endpoint '/users'
    Then validate the Status code '201'
    And validate response against "User" POJO with data:
      | name | <nameValue> |
      | job  | <jobValue>  |

    Examples:
      | nameValue  | jobValue  |
      | Manikandan | Admin     |
      | Karthik    | Developer |

  Scenario: Get User Details without Body
    Given set the URL 'baseUrl'
    And Set header 'Accept' and '*/*'
    When i send the 'GET' request endpoint '/users/1'
    Then validate the Status code '200'
    And validate response data 'username' with 'Bret'

  Scenario: Update User Details
    Given set the URL 'baseUrl'
    And Set header 'Content-Type' and 'application/json'
    And I prepare payload from template "user.json" with data:
      | name | Senthil |
      | job  | Tester  |
    When i send the 'PUT' request endpoint '/users/2'
    Then validate the Status code '200'
    And validate response against "User" POJO with data:
      | name | Senthil |
      | job  | Tester  |

  Scenario: Delete User
    Given set the URL 'baseUrl'
    When i send the 'DELETE' request endpoint '/users/2'
    Then validate the Status code '200'
