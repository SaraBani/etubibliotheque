const student = { id: 1, firstName: 'Alice', lastName: 'Martin', email: 'alice.martin@example.com' };

describe('Gestion des étudiants', () => {
  beforeEach(() => {
    cy.intercept('GET', '/api/students', { fixture: 'students.json' }).as('students');
    cy.login();
    cy.wait('@students');
  });

  it('affiche la liste des étudiants', () => {
    cy.contains('h1', 'Étudiants').should('be.visible');
    cy.contains('Alice').should('be.visible');
    cy.contains('Karim').should('be.visible');
    cy.contains('alice.martin@example.com').should('be.visible');
  });

  it('affiche le détail d’un étudiant', () => {
    cy.intercept('GET', '/api/students/1', { body: student }).as('studentDetail');
    cy.contains('tr', 'Alice').contains('Détail').click();
    cy.wait('@studentDetail');
    cy.contains('h1', 'Détail étudiant').should('be.visible');
    cy.contains('dd', 'Alice').should('be.visible');
    cy.contains('dd', 'alice.martin@example.com').should('be.visible');
  });

  it('ajoute un étudiant', () => {
    const created = { id: 3, firstName: 'Lina', lastName: 'Dupont', email: 'lina.dupont@example.com' };
    cy.intercept('POST', '/api/students', { statusCode: 201, body: created }).as('createStudent');
    cy.intercept('GET', '/api/students/3', { body: created }).as('createdDetail');
    cy.contains('Ajouter un étudiant').click();
    cy.get('[formControlName="firstName"]').type(created.firstName);
    cy.get('[formControlName="lastName"]').type(created.lastName);
    cy.get('[formControlName="email"]').type(created.email);
    cy.contains('button', 'Ajouter').click();
    cy.wait('@createStudent').its('request.body').should('deep.equal', {
      firstName: created.firstName, lastName: created.lastName, email: created.email
    });
    cy.wait('@createdDetail');
    cy.url().should('include', '/students/3');
    cy.contains('dd', 'Lina').should('be.visible');
  });

  it('modifie un étudiant', () => {
    const updated = { ...student, firstName: 'Alicia', email: 'alicia.martin@example.com' };
    let detailCalls = 0;
    cy.intercept('GET', '/api/students/1', (req) => {
      detailCalls += 1;
      req.alias = detailCalls === 1 ? 'studentToEdit' : 'updatedDetail';
      req.reply({ body: detailCalls === 1 ? student : updated });
    });
    cy.intercept('PUT', '/api/students/1', { body: updated }).as('updateStudent');
    cy.contains('tr', 'Alice').contains('Modifier').click();
    cy.wait('@studentToEdit');
    cy.get('[formControlName="firstName"]').clear().type(updated.firstName);
    cy.get('[formControlName="email"]').clear().type(updated.email);
    cy.contains('button', 'Enregistrer').click();
    cy.wait('@updateStudent').its('request.body').should('deep.equal', {
      firstName: 'Alicia', lastName: 'Martin', email: 'alicia.martin@example.com'
    });
    cy.wait('@updatedDetail');
    cy.contains('dd', 'Alicia').should('be.visible');
  });

  it('supprime un étudiant depuis la liste', () => {
    cy.intercept('DELETE', '/api/students/1', { statusCode: 204 }).as('deleteStudent');
    cy.on('window:confirm', () => true);
    cy.contains('tr', 'Alice').contains('button', 'Supprimer').click();
    cy.wait('@deleteStudent');
    cy.wait('@students');
  });

});
