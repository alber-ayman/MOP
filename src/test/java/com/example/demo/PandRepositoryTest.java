package com.example.demo;

import com.example.demo.models.Band;
import com.example.demo.repository.BandsRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class PandRepositoryTest {

    @Autowired
    BandsRepository bandsRepository;

    @Test
    public void pandRepositorySave(){

        //Arrange
        Band band = Band.builder()
                .bandCode("PN001").mainQuantity(1000)
                .height("2").width("2").build();

        //Act
        Band savedBand = bandsRepository.save(band);

        //Assert
        Assertions.assertThat(savedBand).isNotNull();
        Assertions.assertThat(savedBand.getId()).isGreaterThan(0);
    }

}
