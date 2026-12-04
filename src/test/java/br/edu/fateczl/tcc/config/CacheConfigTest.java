package br.edu.fateczl.tcc.config;

import br.edu.fateczl.tcc.dto.financeiro.VisaoGeralFinanceiraResponse;
import br.edu.fateczl.tcc.dto.traje.TrajeResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.cache.support.NoOpCacheManager;
import org.springframework.cache.support.NullValue;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CacheConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CacheAutoConfiguration.class, RedisAutoConfiguration.class))
            .withBean(ObjectMapper.class)
            .withUserConfiguration(CacheConfig.class);

    @Test
    void usaRedisCacheManagerPorPadrao() {
        contextRunner.run(context -> assertThat(context).hasSingleBean(RedisCacheManager.class));
    }

    @Test
    void usaNoOpCacheManagerQuandoCacheTypeNone() {
        contextRunner.withPropertyValues("spring.cache.type=none").run(context -> {
            assertThat(context).doesNotHaveBean(RedisCacheManager.class);
            assertThat(context).hasSingleBean(NoOpCacheManager.class);
        });
    }

    @Test
    void serializerDoCacheFazRoundTripDosDtoCacheados() {
        RedisSerializationContext.SerializationPair<Object> serializer =
                CacheConfig.defaultCacheConfiguration(new JacksonConfig().objectMapper()).getValueSerializationPair();
        VisaoGeralFinanceiraResponse visaoGeral = new VisaoGeralFinanceiraResponse(
                new BigDecimal("100.00"), new BigDecimal("25.00"), new BigDecimal("75.00"), BigDecimal.ZERO);
        TrajeResponse traje = new TrajeResponse(
                1L, null, null, null, null, null, null, null, null, null, null, null, null,
                "data:image/png;base64,abc", LocalDateTime.of(2026, 12, 3, 10, 30));

        assertThat(serializer.read(serializer.write(visaoGeral))).isEqualTo(visaoGeral);
        assertThat(serializer.read(serializer.write(traje))).isEqualTo(traje);
    }

    @Test
    void configuracaoPermiteSerializarAusenciaDeImagemComoNullValue() {
        RedisCacheConfiguration configuration =
                CacheConfig.defaultCacheConfiguration(new JacksonConfig().objectMapper());
        RedisSerializationContext.SerializationPair<Object> serializer = configuration.getValueSerializationPair();

        assertThat(configuration.getAllowCacheNullValues()).isTrue();
        assertThat(serializer.read(serializer.write(NullValue.INSTANCE))).isSameAs(NullValue.INSTANCE);
    }
}
