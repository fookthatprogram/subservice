package rishat.subservice

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class SubserviceApplication

fun main(args: Array<String>) {
	runApplication<SubserviceApplication>(*args)
}
