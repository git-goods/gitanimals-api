package org.gitanimals.identity.infra

import org.gitanimals.core.HttpClientErrorHandler
import org.gitanimals.core.filter.MDCFilter
import org.gitanimals.identity.app.AppleOauth2Api
import org.gitanimals.identity.app.RenderApi
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient
import org.springframework.web.client.support.RestClientAdapter
import org.springframework.web.service.invoker.HttpServiceProxyFactory

@Configuration
class HttpClientConfigurer(
    @Value("\${internal.secret}") private val internalSecret: String,
) {

    @Bean
    fun appleOauth2Api(): AppleOauth2Api {
        val restClient = RestClient
            .builder()
            .defaultStatusHandler(HttpClientErrorHandler())
            .baseUrl("https://appleid.apple.com")
            .build()

        val httpServiceProxyFactory = HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(restClient))
            .build()

        return httpServiceProxyFactory.createClient(AppleOauth2Api::class.java)
    }

    @Bean
    fun identityRenderApi(): RenderApi {
        val restClient = RestClient
            .builder()
            .requestInterceptor { request, body, execution ->
                request.headers.add(MDCFilter.TRACE_ID, MDC.get(MDCFilter.TRACE_ID))
                request.headers.add(INTERNAL_SECRET_KEY, internalSecret)
                execution.execute(request, body)
            }
            .defaultStatusHandler(HttpClientErrorHandler())
            .baseUrl("https://render.gitanimals.org")
            .build()

        val httpServiceProxyFactory = HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(restClient))
            .build()

        return httpServiceProxyFactory.createClient(RenderApi::class.java)
    }

    private companion object {
        private const val INTERNAL_SECRET_KEY = "Internal-Secret"
    }
}
