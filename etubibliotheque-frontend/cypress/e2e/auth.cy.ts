describe('Authentification', () => {
  it('affiche les validations du formulaire de connexion', () => {
    cy.visit('/login');
    cy.contains('button', 'Se connecter').click();
    cy.contains('Veuillez renseigner votre identifiant.').should('be.visible');
    cy.contains('Veuillez renseigner votre mot de passe.').should('be.visible');
  });

  it('connecte un utilisateur avec une API mockée', () => {
    cy.intercept('POST', '/api/login', { statusCode: 200, body: 'fake-jwt-token' }).as('login');
    cy.intercept('GET', '/api/students', { fixture: 'students.json' }).as('students');
    cy.visit('/login');
    cy.get('#login').type('admin');
    cy.get('#password').type('password');
    cy.contains('button', 'Se connecter').click();
    cy.wait('@login').its('request.body').should('deep.equal', { login: 'admin', password: 'password' });
    cy.wait('@students');
    cy.url().should('include', '/students');
  });

  it('affiche une erreur lorsque les identifiants sont incorrects', () => {
    cy.intercept('POST', '/api/login', { statusCode: 401, body: {} }).as('loginError');
    cy.visit('/login');
    cy.get('#login').type('inconnu');
    cy.get('#password').type('incorrect');
    cy.contains('button', 'Se connecter').click();
    cy.wait('@loginError');
    cy.contains('Identifiant ou mot de passe incorrect.').should('be.visible');
  });

  it('crée un compte avec une API mockée', () => {
    cy.intercept('POST', '/api/register', { statusCode: 201, body: {} }).as('register');
    cy.visit('/register');
    cy.get('[formControlName="firstName"]').type('Sara');
    cy.get('[formControlName="lastName"]').type('Martin');
    cy.get('[formControlName="login"]').type('sara');
    cy.get('[formControlName="password"]').type('secret123');
    cy.contains('button', 'Register').click();
    cy.wait('@register').its('request.body').should('deep.equal', {
      firstName: 'Sara', lastName: 'Martin', login: 'sara', password: 'secret123'
    });
    cy.url().should('include', '/login');
  });

  it('valide les champs obligatoires de création de compte', () => {
    cy.visit('/register');
    cy.contains('button', 'Register').click();
    cy.contains('First Name is required').should('be.visible');
    cy.contains('Last Name is required').should('be.visible');
    cy.contains('Login is required').should('be.visible');
    cy.contains('password is required').should('be.visible');
  });
});
