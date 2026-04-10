DOCKER_COMPOSE = docker-compose -f docker/docker-compose.yaml

# default
up:
	$(DOCKER_COMPOSE) up -d

# normal build
build-up:
	$(DOCKER_COMPOSE) build
	$(DOCKER_COMPOSE) up -d

# build the service without using cache
new:
	$(DOCKER_COMPOSE) build --no-cache
	$(DOCKER_COMPOSE) up -d

# rebuild the service but not remove all
re: down up

re-new: fclean new

re-soft:
	$(DOCKER_COMPOSE) down
	$(DOCKER_COMPOSE) build --no-cache
	$(DOCKER_COMPOSE) up -d

# full clean of all the volumes etc
fclean:
	@read -p "Are you sure you want to clean everything? (y/n): " confirm && if [ "$$confirm" = "y" ]; then \
		$(DOCKER_COMPOSE) down -v --rmi all; \
		docker system prune -f --volumes; \
	else \
		echo "Aborted fclean."; \
	fi

logs:
	$(DOCKER_COMPOSE) logs -f

logs-%:
	$(DOCKER_COMPOSE) logs -f $*

# stop the running services but leave volumes intact
down:
	$(DOCKER_COMPOSE) down

# remove only the volumes
clean-volumes:
	@docker volume prune -f

# remove dangling images
clean-images:
	@docker image prune -f

# remove dangling images, volumes, containers, networks
clean-all:
	@docker system prune --volumes -f

rebuild-%:
	$(DOCKER_COMPOSE) build --no-cache $*
	$(DOCKER_COMPOSE) up -d $*

# exec into container with custom instructions for database containers
exec-%:
	@if [ "$*" = "main-db" ]; then \
		echo "You are about to enter the user-db container."; \
		echo "To access PostgreSQL, run: psql -U myuser -d myuserdb"; \
		docker exec -it $* bash; \
	elif [ "$*" = "auth-db" ]; then \
		echo "You are about to enter the auth-db container."; \
		echo "To access PostgreSQL, run: psql -U myauthuser -d myauthdb"; \
		docker exec -it $* bash; \
	elif [ "$*" = "task-db" ]; then \
		echo "You are about to enter the task-db container."; \
		echo "To access PostgreSQL, run: psql -U mytaskuser -d mytaskdb"; \
		docker exec -it $* bash; \
	  elif [ "$*" = "user-service" ]; then \
	    echo "You are about to enter the user-service container."; \
	    echo "To access PostgreSQL, run psql -h user-db -U myuser -d myuserdb\n or run psql -h user-db -U mytestuser -d myusertestdb"; \
	    docker exec -it $* sh; \
	else \
		echo "You are about to enter the $* container."; \
		docker exec -it $* sh; \
	fi

.PHONY: up build-nocache re fclean logs down clean-volumes clean-images clean-all superuser rebuild