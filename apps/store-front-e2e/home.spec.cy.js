describe('Page d\'accueil', () => {
    it('devrait afficher le titre correct', () => {
        cy.visit('/'); // Visite la page d'accueil
        cy.contains('h1', 'Store Management'); // Vérifie que le titre est correct
    });
});