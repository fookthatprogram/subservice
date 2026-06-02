package rishat.subservice.exception

class SubscriptionNotFoundException(val id: Long) :
    RuntimeException("Tried to find subscription with $id, but not found")