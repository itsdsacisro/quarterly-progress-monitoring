package sac.itsd.qpr.login;

import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Component
public class StringToAuthorityConverter implements Converter<String, Authority> {

    private final AuthorityRepository authorityRepository;

    public StringToAuthorityConverter(AuthorityRepository authorityRepository) {
        this.authorityRepository = authorityRepository;
    }

    @Override
    public Authority convert(@NonNull String name) {
        Authority authority = authorityRepository.findByName(name);
        if (authority == null) {
            throw new IllegalArgumentException("Invalid authority: " + name);
        }
        return authority;
    }
}

