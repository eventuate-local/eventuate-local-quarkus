package io.eventuate.javaclient.quarkus.events;

import io.eventuate.Subscriber;
import io.eventuate.javaclient.eventdispatcher.EventDispatcherInitializer;
import io.quarkus.runtime.Startup;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Startup
@Singleton
public class EventHandlerRegistrar {

  @Inject
  EventDispatcherInitializer eventDispatcherInitializer;

  @Inject
  Instance<Subscriber> subscribers;

  @PostConstruct
  public void registerEventHandlers() {
    subscribers.stream().forEach(subscriber -> {
      Class<?> actualClass = subscriber.getClass();
      String name = subscriber.getClass().getSimpleName();
      name = String.valueOf(name.charAt(0)).toLowerCase() + name.substring(1);
      eventDispatcherInitializer.registerEventHandler(subscriber, name, actualClass);
    });
  }
}
