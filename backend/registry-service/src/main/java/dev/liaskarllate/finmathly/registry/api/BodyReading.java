package dev.liaskarllate.finmathly.registry.api;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.annotation.Nulls;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.ConstructorDetector;
import tools.jackson.databind.json.JsonMapper;

/**
 * Reads the body of a request as the contract of the API writes it: a required property must be in the body, even
 * when its value may be null, so that a client that leaves one out is told so, and its absence is never read as null.
 * No list of the contract takes a null among its items, so a null there is refused too.
 *
 * <p>Only the bodies of the API are read this way. The mapper of the service also reads the stored snapshots, which
 * may lack a property that the format gained after they were stored, so it stays as it is.
 */
@Configuration(proxyBeanMethods = false)
class BodyReading implements WebMvcConfigurer {

    private final JsonMapper json;

    BodyReading(JsonMapper json) {
        this.json = json;
    }

    @Override
    public void configureMessageConverters(HttpMessageConverters.ServerBuilder converters) {
        // A generated class takes its required properties in a constructor, and Jackson can only miss a property
        // that a constructor takes, so the body is read through that constructor.
        JsonMapper asTheContractWrites = json.rebuild()
                .constructorDetector(ConstructorDetector.USE_PROPERTIES_BASED.withAllowImplicitWithDefaultConstructor(true))
                .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                .changeDefaultNullHandling(nulls -> nulls.withContentNulls(Nulls.FAIL))
                .build();

        converters.withJsonConverter(new JacksonJsonHttpMessageConverter(asTheContractWrites));
    }
}
