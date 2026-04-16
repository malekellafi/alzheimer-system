package org.example.alzheimerapp.services;

import org.example.alzheimerapp.entities.Article;
import org.example.alzheimerapp.entities.TargetAudience;
import org.example.alzheimerapp.repositories.ArticleRepository;
import org.example.alzheimerapp.services.implementing.ArticleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Article Service Unit Tests")
class ArticleServiceImplTest {

    @Mock
    private ArticleRepository articleRepository;

    @InjectMocks
    private ArticleServiceImpl articleService;

    private Article testArticle;

    @BeforeEach
    void setUp() {
        // Créer un article de test
        testArticle = new Article();
        testArticle.setId(1);
        testArticle.setTitle("Understanding Alzheimer's Disease");
        testArticle.setContent("Alzheimer's disease is a progressive neurological disorder...");
        testArticle.setCategory("Medical");
        testArticle.setTargetAudience(TargetAudience.SOIGNANT);
    }

    // ==================== TESTS CRUD ====================

    @Test
    @DisplayName("Should get all articles successfully")
    void testGetAllArticles() {
        // Arrange
        List<Article> articles = Arrays.asList(testArticle);
        when(articleRepository.findAll()).thenReturn(articles);

        // Act
        List<Article> result = articleService.getAllArticles();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Understanding Alzheimer's Disease", result.get(0).getTitle());
        verify(articleRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no articles exist")
    void testGetAllArticlesEmpty() {
        // Arrange
        when(articleRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<Article> result = articleService.getAllArticles();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(articleRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get article by ID successfully")
    void testGetArticleById() {
        // Arrange
        when(articleRepository.findById(1)).thenReturn(Optional.of(testArticle));

        // Act
        Article result = articleService.getArticleById(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Understanding Alzheimer's Disease", result.getTitle());
        assertEquals("Medical", result.getCategory());
        verify(articleRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Should throw exception when article not found by ID")
    void testGetArticleByIdNotFound() {
        // Arrange
        when(articleRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            articleService.getArticleById(999);
        });
        
        assertTrue(exception.getMessage().contains("Article not found"));
        verify(articleRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("Should create article successfully")
    void testCreateArticle() {
        // Arrange
        when(articleRepository.save(any(Article.class))).thenReturn(testArticle);

        // Act
        Article result = articleService.createArticle(testArticle);

        // Assert
        assertNotNull(result);
        assertEquals("Understanding Alzheimer's Disease", result.getTitle());
        assertEquals("Medical", result.getCategory());
        assertEquals(TargetAudience.SOIGNANT, result.getTargetAudience());
        verify(articleRepository, times(1)).save(testArticle);
    }

    @Test
    @DisplayName("Should update article successfully")
    void testUpdateArticle() {
        // Arrange
        testArticle.setTitle("Updated Title");
        when(articleRepository.existsById(1)).thenReturn(true);
        when(articleRepository.save(any(Article.class))).thenReturn(testArticle);

        // Act
        Article result = articleService.updateArticle(testArticle);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Title", result.getTitle());
        verify(articleRepository, times(1)).existsById(1);
        verify(articleRepository, times(1)).save(testArticle);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent article")
    void testUpdateArticleNotFound() {
        // Arrange
        when(articleRepository.existsById(999)).thenReturn(false);
        testArticle.setId(999);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            articleService.updateArticle(testArticle);
        });
        
        assertTrue(exception.getMessage().contains("Article not found"));
        verify(articleRepository, times(1)).existsById(999);
        verify(articleRepository, never()).save(any(Article.class));
    }

    @Test
    @DisplayName("Should delete article successfully")
    void testDeleteArticle() {
        // Arrange
        Integer articleId = 1;
        doNothing().when(articleRepository).deleteById(articleId);

        // Act
        articleService.deleteArticle(articleId);

        // Assert
        verify(articleRepository, times(1)).deleteById(articleId);
    }

    // ==================== TESTS DE VALIDATION MÉTIER ====================

    @Test
    @DisplayName("Should handle article with all fields populated")
    void testArticleWithAllFields() {
        // Arrange
        testArticle.setTitle("Complete Article");
        testArticle.setContent("Full content here...");
        testArticle.setCategory("Research");
        testArticle.setTargetAudience(TargetAudience.AIDANT);
        
        when(articleRepository.save(any(Article.class))).thenReturn(testArticle);

        // Act
        Article result = articleService.createArticle(testArticle);

        // Assert
        assertNotNull(result);
        assertEquals("Complete Article", result.getTitle());
        assertEquals("Full content here...", result.getContent());
        assertEquals("Research", result.getCategory());
        assertEquals(TargetAudience.AIDANT, result.getTargetAudience());
        verify(articleRepository, times(1)).save(testArticle);
    }

    @Test
    @DisplayName("Should handle article for different target audiences")
    void testArticleTargetAudiences() {
        // Arrange & Act & Assert
        
        // Article pour SOIGNANT
        testArticle.setTargetAudience(TargetAudience.SOIGNANT);
        when(articleRepository.save(any(Article.class))).thenReturn(testArticle);
        Article soignantArticle = articleService.createArticle(testArticle);
        assertEquals(TargetAudience.SOIGNANT, soignantArticle.getTargetAudience());
        
        // Article pour AIDANT
        testArticle.setTargetAudience(TargetAudience.AIDANT);
        Article aidantArticle = articleService.createArticle(testArticle);
        assertEquals(TargetAudience.AIDANT, aidantArticle.getTargetAudience());
        
        // Article pour ALL
        testArticle.setTargetAudience(TargetAudience.ALL);
        Article allArticle = articleService.createArticle(testArticle);
        assertEquals(TargetAudience.ALL, allArticle.getTargetAudience());
        
        verify(articleRepository, times(3)).save(testArticle);
    }

    @Test
    @DisplayName("Should handle multiple articles with same category")
    void testMultipleArticlesSameCategory() {
        // Arrange
        Article article1 = new Article();
        article1.setId(1);
        article1.setTitle("Article 1");
        article1.setCategory("Medical");
        
        Article article2 = new Article();
        article2.setId(2);
        article2.setTitle("Article 2");
        article2.setCategory("Medical");
        
        Article article3 = new Article();
        article3.setId(3);
        article3.setTitle("Article 3");
        article3.setCategory("Medical");
        
        List<Article> articles = Arrays.asList(article1, article2, article3);
        when(articleRepository.findAll()).thenReturn(articles);

        // Act
        List<Article> result = articleService.getAllArticles();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(a -> "Medical".equals(a.getCategory())));
        verify(articleRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should update article content")
    void testUpdateArticleContent() {
        // Arrange
        String originalContent = "Original content";
        String updatedContent = "Updated content with more information";
        
        testArticle.setContent(originalContent);
        when(articleRepository.existsById(1)).thenReturn(true);
        when(articleRepository.save(any(Article.class))).thenReturn(testArticle);
        
        // Act
        testArticle.setContent(originalContent);
        Article result1 = articleService.updateArticle(testArticle);
        String content1 = result1.getContent(); // Capturer immédiatement
        
        testArticle.setContent(updatedContent);
        Article result2 = articleService.updateArticle(testArticle);
        String content2 = result2.getContent(); // Capturer immédiatement

        // Assert
        assertEquals(originalContent, content1);
        assertEquals(updatedContent, content2);
        verify(articleRepository, times(2)).existsById(1);
        verify(articleRepository, times(2)).save(testArticle);
    }

    @Test
    @DisplayName("Should handle article with long content")
    void testArticleWithLongContent() {
        // Arrange
        StringBuilder longContent = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longContent.append("This is a very long article content. ");
        }
        
        testArticle.setContent(longContent.toString());
        when(articleRepository.save(any(Article.class))).thenReturn(testArticle);

        // Act
        Article result = articleService.createArticle(testArticle);

        // Assert
        assertNotNull(result);
        assertTrue(result.getContent().length() > 10000);
        verify(articleRepository, times(1)).save(testArticle);
    }

    @Test
    @DisplayName("Should handle article with special characters in title")
    void testArticleWithSpecialCharacters() {
        // Arrange
        testArticle.setTitle("Alzheimer's: A Guide for Caregivers & Families (2024)");
        when(articleRepository.save(any(Article.class))).thenReturn(testArticle);

        // Act
        Article result = articleService.createArticle(testArticle);

        // Assert
        assertNotNull(result);
        assertEquals("Alzheimer's: A Guide for Caregivers & Families (2024)", result.getTitle());
        verify(articleRepository, times(1)).save(testArticle);
    }

    @Test
    @DisplayName("Should handle different article categories")
    void testArticleCategories() {
        // Arrange & Act & Assert
        
        testArticle.setCategory("Medical");
        when(articleRepository.save(any(Article.class))).thenReturn(testArticle);
        Article medicalArticle = articleService.createArticle(testArticle);
        assertEquals("Medical", medicalArticle.getCategory());
        
        testArticle.setCategory("Research");
        Article researchArticle = articleService.createArticle(testArticle);
        assertEquals("Research", researchArticle.getCategory());
        
        testArticle.setCategory("Lifestyle");
        Article lifestyleArticle = articleService.createArticle(testArticle);
        assertEquals("Lifestyle", lifestyleArticle.getCategory());
        
        verify(articleRepository, times(3)).save(testArticle);
    }

    @Test
    @DisplayName("Should get multiple articles successfully")
    void testGetMultipleArticles() {
        // Arrange
        Article article1 = new Article();
        article1.setId(1);
        article1.setTitle("Article 1");
        article1.setTargetAudience(TargetAudience.SOIGNANT);
        
        Article article2 = new Article();
        article2.setId(2);
        article2.setTitle("Article 2");
        article2.setTargetAudience(TargetAudience.AIDANT);
        
        Article article3 = new Article();
        article3.setId(3);
        article3.setTitle("Article 3");
        article3.setTargetAudience(TargetAudience.ALL);
        
        List<Article> articles = Arrays.asList(article1, article2, article3);
        when(articleRepository.findAll()).thenReturn(articles);

        // Act
        List<Article> result = articleService.getAllArticles();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(TargetAudience.SOIGNANT, result.get(0).getTargetAudience());
        assertEquals(TargetAudience.AIDANT, result.get(1).getTargetAudience());
        assertEquals(TargetAudience.ALL, result.get(2).getTargetAudience());
        verify(articleRepository, times(1)).findAll();
    }
}
