package service;

import com.example.svanernesentreprisebackend.dto.ClarificationRequest;
import com.example.svanernesentreprisebackend.dto.ClarificationResponse;
import com.example.svanernesentreprisebackend.dto.QuestionAnswer;
import com.example.svanernesentreprisebackend.service.ClarificationService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


public class ClarificationServiceTest {


    ClarificationService clarificationService = new ClarificationService();


    private ClarificationRequest request(String description, QuestionAnswer... answers) {
        ClarificationRequest request = new ClarificationRequest();
        request.setDescription(description);
        request.setAnswers(new ArrayList<>(List.of(answers)));
        return request;
    }

    private QuestionAnswer answer(String question, String answer) {
        QuestionAnswer questionAnswer = new QuestionAnswer();
        questionAnswer.setQuestion(question);
        questionAnswer.setAnswer(answer);
        return questionAnswer;
    }


    @Test
    void clarifyRejectsJobsTheCompanyDoesNotDo() {

        //Act
        ClarificationResponse result = clarificationService.clarify(request("Jeg skal have fældet et stort træ i haven"));

        //Assert
        assertTrue(result.isOutOfScope());
        assertFalse(result.isNeedsClarification());
        assertTrue(result.getQuestions().isEmpty());
        assertTrue(result.getMessage().contains("kontaktformularen"));
    }


    @Test
    void clarifyDoesNotRejectNormalJobsWithTheWordHave() {

        //Act - "have" er et almindeligt ord og må ikke give afvisning
        ClarificationResponse result = clarificationService.clarify(request("Jeg vil gerne have nyt klikgulv i stuen"));

        //Assert
        assertFalse(result.isOutOfScope());
    }


    @Test
    void clarifyAsksForSizeWhenItIsMissing() {

        //Act
        ClarificationResponse result = clarificationService.clarify(request("Jeg vil gerne lave mit badeværelse om med nye fliser"));

        //Assert
        assertTrue(result.isNeedsClarification());
        assertTrue(result.getQuestions().contains(ClarificationService.QUESTION_SIZE));
    }


    @Test
    void clarifyAsksAboutWallsWhenPainting() {

        //Act
        ClarificationResponse result = clarificationService.clarify(request("Male 45 m² vægge i stuen"));

        //Assert
        assertEquals(List.of(ClarificationService.QUESTION_WALLS), result.getQuestions());
    }


    @Test
    void clarifyIsDoneWhenDescriptionIsClear() {

        //Act
        ClarificationResponse result = clarificationService.clarify(request("Male et rum på 25 m², væggene er fine"));

        //Assert
        assertFalse(result.isNeedsClarification());
        assertTrue(result.getQuestions().isEmpty());
        assertFalse(result.isOutOfScope());
    }


    @Test
    void clarifyDoesNotAskAgainWhenCustomerHasAnswered() {

        //Arrange
        ClarificationRequest request = request("Nyt klikgulv i stuen",
                answer(ClarificationService.QUESTION_SIZE, "ca. 30 m²"),
                answer(ClarificationService.QUESTION_OLD_FLOOR, "Nej, det ligger tæppe som skal blive"));

        //Act
        ClarificationResponse result = clarificationService.clarify(request);

        //Assert
        assertFalse(result.isNeedsClarification());
        assertTrue(result.getQuestions().isEmpty());
    }


    @Test
    void clarifyDoesNotAskAboutElectricalWork() {

        //Act - el og VVS skal altid besigtiges
        ClarificationResponse result = clarificationService.clarify(request("Flytte to stikkontakter i køkkenet"));

        //Assert
        assertFalse(result.isNeedsClarification());
        assertFalse(result.isOutOfScope());
    }


}
