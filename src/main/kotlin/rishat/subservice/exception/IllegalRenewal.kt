package rishat.subservice.exception

class IllegalRenewal(val id: Long, val reason: String) :
    RuntimeException("Tried to renew subscription with $id, but not $reason")