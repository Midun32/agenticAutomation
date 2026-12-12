@crud-dashboard
  As a user of the inventory dashboard
  I want to manage products and search the inventory
  So that product data and inventory summaries stay accurate

  Background:
    Given I open the CRUD dashboard

  @smoke
  Scenario: Show the initial inventory and summary
    Then the initial dashboard shows 20 total products
    And the initial dashboard shows 16 active products
    And the initial dashboard shows 7 low-stock products
    And the initial dashboard inventory value is "$36,356.15"
    And the initial dashboard product count reads "Showing 20 of 20 products"

  @create
  Scenario: Create a product
    When I add a product with these details:
      | Name               | Desk Organizer Tray |
      | SKU                | OFF-2006            |
      | Category           | Office              |
      | Price              | 15.50               |
      | Stock              | 40                  |
      | Release date       | 2025-03-01          |
    And I save the product
    Then the product dialog closes
    And I see the toast 'Product "Desk Organizer Tray" added.'
    And the first product row has SKU "OFF-2006"
    And the summary shows 21 products
    And the inventory value is "$36,976.15"

  @validation
  Scenario: Validate required product fields and field rules
    When I open the add product dialog
    And I save the form with all fields empty
    Then each required field shows its validation message
    And focus moves to the Name field
    And no product is created
    When I enter SKU "AB-12"
    Then I see the validation message "SKU must look like ABC-1234."
    When I enter the existing SKU "ELC-1001"
    Then I see the validation message "SKU ELC-1001 is already used by Wireless Mouse."
    When I enter price "abc"
    Then I see the validation message "Price must be a number."
    When I enter price "0"
    Then I see the validation message "Price must be greater than 0."
    When I enter price "12.345"
    Then I see the validation message "Price can have at most 2 decimal places."
    When I enter price "10001"
    Then I see the validation message "Price can't exceed 10,000."
    When I enter stock "2.5"
    Then I see the validation message "Stock must be a whole number."
    When I enter stock "-1"
    Then I see the validation message "Stock can't be negative."
    When I enter release date "2019-12-31"
    Then I see the validation message "Release date can't be before 2020-01-01."

  @edit
  Scenario: Edit products without flagging their own SKU and recalculate inventory
    When I edit the product with SKU "ELC-1001"
    And I change its price to "19.99"
    And I save the product
    Then the product with SKU "ELC-1001" shows price "$19.99"
    And I see an update confirmation toast
    When I edit the product with SKU "KIT-3002"
    And I change its stock to "30"
    And I save the product
    Then the summary shows 6 products with low stock
    And the inventory value is "$37,239.80"

  @delete
  Scenario: Cancel and confirm product deletion
    When I choose to delete the product with SKU "ELC-1004"
    And I cancel the delete confirmation
    Then the product with SKU "ELC-1004" remains in the table
    And the summary still shows 20 products
    When I choose to delete the product with SKU "ELC-1004"
    And I confirm the delete
    Then the product with SKU "ELC-1004" is not in the table
    And the summary shows 19 products
    And the summary shows 6 products with low stock

  @save-state
  Scenario: Prevent duplicate submission while a product is saving
    When I open the add product dialog
    And I fill in a valid new product
    And I submit the product
    Then the save button shows "Saving…"
    And the save button is disabled
    When the save completes
    Then exactly one copy of the new product appears in the table

  @save-failure
  Scenario: Retry a save after a simulated server error
    When I enable "Fail the next save"
    And I edit the product with SKU "ELC-1001"
    And I change its price to "25.00"
    And I save the product
    Then an HTTP 500 error is shown inside the dialog
    And the product dialog remains open with my changes
    And "Fail the next save" is turned off
    When I save the product again
    Then the product dialog closes
    And the product with SKU "ELC-1001" shows price "$25.00"

  @unsaved-changes
  Scenario: Keep or discard unsaved product changes
    When I edit the product with SKU "ELC-1001"
    And I change its name without saving
    And I cancel the edit
    Then I see the prompt "Discard your unsaved changes?"
    When I choose to keep editing
    Then the product dialog remains open with my change
    When I cancel the edit again
    And I discard my changes
    Then the product dialog closes
    And the product with SKU "ELC-1001" still has its original name

  @search
  Scenario: Search products by SKU and filter by category
    When I search for "kit-300"
    Then the table shows the 5 matching Kitchen products
    And the table shows "Showing 5 of 20 products"
    When I clear the search
    And I filter the category to "Outdoor"
    Then the table shows the 5 Outdoor products
    And the table shows "Showing 5 of 20 products"

  @reset
  Scenario: Restore the default inventory after a page reload
    When I delete the product with SKU "ELC-1001"
    And I reload the page
    Then the summary shows 20 products
    And the summary shows 16 active products
    And the summary shows 7 products with low stock
    And the inventory value is "$36,356.15"
    And the product with SKU "ELC-1001" is in the table
