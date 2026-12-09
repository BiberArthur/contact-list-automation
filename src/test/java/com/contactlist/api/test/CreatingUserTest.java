package com.contactlist.api.test;

import com.contactlist.api.specs.UserApi;
import com.contactlist.api.model.NewUser;
import com.github.javafaker.Faker;
import org.junit.jupiter.api.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.hamcrest.CoreMatchers.*;

public class CreatingUserTest extends UserApi {
    private final Faker faker = new Faker();
    private String token;


    @BeforeEach
    public void setUp() {
        token = null;
    }

    @Test
    @DisplayName("Should throw an error when creating a duplicate user")
    public void createUserDuplicateDataShowsErrorTest() {

        NewUser firstUser = NewUser.builder()
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                .email(faker.internet().emailAddress())
                .password(faker.internet().password()).build();

        ValidatableResponse response1 = createUser(firstUser);
        response1.assertThat()
                .statusCode(HttpStatus.SC_CREATED)
                .body("token", notNullValue());

        token = response1.extract().path("token");

        ValidatableResponse response2 = createUser(firstUser);
        response2.assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", equalTo("Email address is already in use"));
    }

    @Test
    @DisplayName("Should throw an error when creating a user without a first name")
    public void createUserWithoutFirstNameShowsErrorTest() {
       NewUser userWitchFisName = NewUser.builder()
               .lastName(faker.name().lastName())
               .email(faker.internet().emailAddress())
               .password(faker.internet().password()).build();

        ValidatableResponse response = createUser(userWitchFisName);

        response.assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", containsString("Path `firstName` is required."));

    }

    @Test
    @DisplayName("Should throw an error when creating a user without a last name")
    public void createUserWithoutLastNameShowsErrorTest() {
        NewUser userWitchLastName = NewUser.builder()
                .firstName(faker.name().firstName())
                .email(faker.internet().emailAddress())
                .password(faker.internet().password()).build();

        ValidatableResponse response = createUser(userWitchLastName);

        response.assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", containsString("Path `lastName` is required."));
    }

    @Test
    @DisplayName("Should throw an error when creating a user without a email")
    public void createUserWithoutEmailShowsErrorTest() {
        NewUser userWitchEmail = NewUser.builder()
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                //.email("")
                .password(faker.internet().password()).build();

        ValidatableResponse response = createUser(userWitchEmail);

        response.assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", containsString("Email is invalid"));
    }

    @Test
    @DisplayName("Should throw an error when creating a user without a password")
    public void createUserWithoutPasswordShowsErrorTest() {
        NewUser userWitchPassword = NewUser.builder()
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                .email(faker.internet().emailAddress()).build();

        ValidatableResponse response = createUser(userWitchPassword);

        response.assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", containsString("password: Path `password` is required."));
    }
    @ParameterizedTest
    @ValueSource(strings = {
            "S",
            "St",
            "StenStenSt",
            "StenStenStenStenSte",
            "StenStenStenStenSten",
            " Sten ",
            "St en",
            "Иван-!@#",
            "Иван 11",
            "111"
    } )
    @DisplayName("Should create user when first name is valid")
    public void createUserWithValidFirstNameTest(String validFirstName) {
        NewUser ivan = NewUser.builder()
                .firstName(validFirstName)
                .lastName(faker.name().lastName())
                .email(faker.internet().emailAddress())
                .password(faker.internet().password()).build();

        ValidatableResponse response = createUser(ivan);
            response.assertThat()
                    .statusCode(HttpStatus.SC_CREATED)
                    .body("token",notNullValue());

            token = response.extract().path("token");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "StenStenStenStenStenS",
            "StenStenStenStenStenSt",
            "  "
    })
    @DisplayName("Should throw an error if first name is not valid")
    public void createUserWithTooNotValidFirstNameTest(String notValidFirstName){
        NewUser user = NewUser.builder()
                .firstName(notValidFirstName)
                .lastName(faker.name().lastName())
                .email(faker.internet().emailAddress())
                .password(faker.internet().password()).build();

        ValidatableResponse response = createUser(user);
        response.assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", containsString("firstName"));
    }


@ParameterizedTest
@ValueSource(strings = {
        "а@yadex.ru",
        "аb@yadex.ru",
        "123456789012345678901234567890@b.ru",
        "123456789012345678901234567890123456789012345678901234567890123@gmail.com",
        "1234567890123456789012345678901234567890123456789012345678901234@gmail.com"
})
@DisplayName("Should create user when email is valid")
public void createUserWitchValidEmail(String validEmail){
        NewUser user = NewUser.builder()
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                .email(validEmail)
                .password(faker.internet().password()).build();

        ValidatableResponse response = createUser(user);
        response.assertThat()
                .statusCode(HttpStatus.SC_CREATED)
                .body("token", notNullValue());
        token = response.extract().path("token");
}
@ParameterizedTest
@NullAndEmptySource
@ValueSource(strings = {
        "12345678901234567890123456789012345678901234567890123456789012312345@gmail.com",
        "123456789012345678901234567890123456789012345678901234567890123123451@gmail.com",
        "testmail.ru",
        "@mail.ru",
        "test@",
        "test@mail",
        "test@mail.",
        "test@@mail.ru",
        "te st@mail.ru",
})
@DisplayName("Should throw an error if Email is not valid")
public void createUserWhenEmailIsInvalidShowsError(String invalidEmail){
        NewUser user = NewUser.builder()
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                .email(invalidEmail)
                .password(faker.internet().password()).build();
        ValidatableResponse response = createUser(user);
        response.assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", containsString("Email"));
        token = response.extract().path("token");

}

@ParameterizedTest
@ValueSource (strings = {
        "123456",
        "Passwor",
        "Password",
        "Password12Password12Password12Password12Password12Password12Password12Password12Password12Password1",
        "Password12Password12Password12Password12Password12Password12Password12Password12Password12Password12"
})
@DisplayName("Should create user when password is valid")
public void createUserWhenPasswordValid(String validPassword){
        NewUser user = NewUser.builder()
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                .email(faker.internet().emailAddress())
                .password(validPassword).build();
        ValidatableResponse response = createUser(user);
        response.assertThat()
                .statusCode(HttpStatus.SC_CREATED)
                .body("token", notNullValue());
        token = response.extract().path("token");
}

@ParameterizedTest
@NullAndEmptySource
@ValueSource(strings = {
        "P",
        "Pa",
        "Paswo",
        "Paswor",
        "Password12Password12Password12Password12Password12Password12Password12Password12Password12Password121",
        "Password12Password12Password12Password12Password12Password12Password12Password12Password12Password1212"
})
@DisplayName("Should create user when password is invalid")
public void createUserWhenPasswordInvalid(String invalidPassword){
        NewUser user = NewUser.builder()
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                .email(faker.internet().emailAddress())
                .password(invalidPassword).build();

        ValidatableResponse response = createUser(user);
        response.assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("message", containsString("User validation failed"));
}



    @AfterEach
    public void tearDown() {
        if (token != null) {
            deleteUser(token);
        }
    }

}