package junrain.config.http

import junrain.product.command.infrastructure.http.MemberApiClient
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.ClientHttpRequestFactory
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.client.RestClient
import org.springframework.web.client.support.RestClientAdapter
import org.springframework.web.service.invoker.HttpServiceProxyFactory
import java.time.Duration

@Configuration
class RestClientConfig {
    @Bean
    fun memberApiClient(
        @Value("\${external.services.member.url}") url: String
    ): MemberApiClient {
        val restClient = RestClient.builder()
            .baseUrl(url)
            .requestFactory(clientHttpRequestFactory())
            .build()

        val adapter = RestClientAdapter.create(restClient)

        return HttpServiceProxyFactory
            .builderFor(adapter)
            .build()
            .createClient(MemberApiClient::class.java)
    }

    @Bean
    fun clientHttpRequestFactory(): ClientHttpRequestFactory {
        val factory = SimpleClientHttpRequestFactory().apply {
            setConnectTimeout(Duration.ofSeconds(1))
            setReadTimeout(Duration.ofSeconds(3))
        }
        return factory
    }
}