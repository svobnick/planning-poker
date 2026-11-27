package com.svobnick.planning_poker.configuration

import org.springframework.context.annotation.Configuration
import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import org.springframework.web.servlet.resource.PathResourceResolver

/**
 * Serves the built frontend from classpath:/static. Any path that isn't a real file
 * (like /room/{id} or /about) gets index.html, so the React router can handle it
 * and invite links work when opened directly.
 */
@Configuration
open class SpaConfig : WebMvcConfigurer {

    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        registry.addResourceHandler("/**")
            .addResourceLocations("classpath:/static/")
            .resourceChain(true)
            .addResolver(object : PathResourceResolver() {
                override fun getResource(resourcePath: String, location: Resource): Resource? {
                    val requested = location.createRelative(resourcePath)
                    if (requested.exists() && requested.isReadable) {
                        return requested
                    }
                    if (resourcePath.startsWith("api/") || resourcePath.substringAfterLast('/').contains('.')) {
                        return null // unknown API paths and missing files must stay 404, not return the page
                    }
                    return ClassPathResource("/static/index.html").takeIf { it.exists() }
                }
            })
    }
}
