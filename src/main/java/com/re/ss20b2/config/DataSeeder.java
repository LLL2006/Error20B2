package com.ex02.config;

import com.ex02.entity.Account;
import com.ex02.entity.Artwork;
import com.ex02.entity.Role;
import com.ex02.repository.AccountRepository;
import com.ex02.repository.ArtworkRepository;
import com.ex02.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final ArtworkRepository artworkRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (accountRepository.count() > 0) {
            return;
        }

        Role adminRole = roleRepository.save(new Role(null, "ROLE_ADMIN"));
        Role artistRole = roleRepository.save(new Role(null, "ROLE_ARTIST"));

        Account admin = new Account();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setActive(true);
        admin.setRoles(Set.of(adminRole));

        Account artist1 = new Account();
        artist1.setUsername("artist1");
        artist1.setPassword(passwordEncoder.encode("123456"));
        artist1.setActive(true);
        artist1.setRoles(Set.of(artistRole));

        Account artist2 = new Account();
        artist2.setUsername("artist2");
        artist2.setPassword(passwordEncoder.encode("123456"));
        artist2.setActive(true);
        artist2.setRoles(Set.of(artistRole));

        List<Account> savedAccounts = accountRepository.saveAll(List.of(admin, artist1, artist2));

        Account savedArtist1 = savedAccounts.stream()
                .filter(account -> account.getUsername().equals("artist1"))
                .findFirst()
                .orElseThrow();
        Account savedArtist2 = savedAccounts.stream()
                .filter(account -> account.getUsername().equals("artist2"))
                .findFirst()
                .orElseThrow();

        Artwork publicArtworkOfArtist1 = new Artwork();
        publicArtworkOfArtist1.setTitle("Sunrise Canvas");
        publicArtworkOfArtist1.setDescription("Tac pham cong khai cua artist1");
        publicArtworkOfArtist1.setPublished(true);
        publicArtworkOfArtist1.setOwner(savedArtist1);

        Artwork privateArtworkOfArtist1 = new Artwork();
        privateArtworkOfArtist1.setTitle("Private Sketch");
        privateArtworkOfArtist1.setDescription("Tac pham an cua artist1");
        privateArtworkOfArtist1.setPublished(false);
        privateArtworkOfArtist1.setOwner(savedArtist1);

        Artwork publicArtworkOfArtist2 = new Artwork();
        publicArtworkOfArtist2.setTitle("Ocean Memory");
        publicArtworkOfArtist2.setDescription("Tac pham cong khai cua artist2");
        publicArtworkOfArtist2.setPublished(true);
        publicArtworkOfArtist2.setOwner(savedArtist2);

        Artwork privateArtworkOfArtist2 = new Artwork();
        privateArtworkOfArtist2.setTitle("Hidden Portrait");
        privateArtworkOfArtist2.setDescription("Tac pham an cua artist2");
        privateArtworkOfArtist2.setPublished(false);
        privateArtworkOfArtist2.setOwner(savedArtist2);

        artworkRepository.saveAll(List.of(
                publicArtworkOfArtist1,
                privateArtworkOfArtist1,
                publicArtworkOfArtist2,
                privateArtworkOfArtist2
        ));
    }
}
