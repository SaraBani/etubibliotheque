/// <reference types="cypress" />

Cypress.Commands.add('login', () => {
  cy.intercept('POST', '/api/login', { statusCode: 200, body: 'fake-jwt-token' }).as('login');
  cy.visit('/login');
  cy.get('#login').type('admin');
  cy.get('#password').type('password');
  cy.contains('button', 'Se connecter').click();
  cy.wait('@login');
  cy.url().should('include', '/students');
});

declare global {
  namespace Cypress {
    interface Chainable {
      login(): Chainable<void>;
    }
  }
}

export {};
