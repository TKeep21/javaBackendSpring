package app.localization;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;


@Service
public class LocalizationService {
    private final MessageSource messageSource;
    private final LocaleHolder localeHolder;

     public LocalizationService(MessageSource messageSource, LocaleHolder localeHolder){
         this.localeHolder = localeHolder;
         this.messageSource = messageSource;

     }

     public String getMessage(String code, Object... args){
         return messageSource.getMessage(code,args,localeHolder.getCurrentLocale());
     }
}
