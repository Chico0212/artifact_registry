DB_URL  ?= jdbc:postgresql://postgres:5432/artifact_registry_database
DB_USER ?= francisco
DB_PASS ?= neto

LIQUIBASE_IMAGE ?= liquibase/liquibase:latest

LIQUIBASE = docker run --rm \
	--network artifact-network \
	-v "$(CURDIR)":/liquibase/changelog \
	-v "$(CURDIR)/lib/postgresql.jar":/liquibase/lib/postgresql.jar:ro \
	$(LIQUIBASE_IMAGE) \
	--changelog-file=changelogs.yaml \
	--url=$(DB_URL) \
	--username=$(DB_USER) \
	--password=$(DB_PASS)

.PHONY: update drop status

update:
	$(LIQUIBASE) update

drop:
	$(LIQUIBASE) drop-all

status:
	$(LIQUIBASE) status

rollback:
	$(LIQUIBASE) rollback-count --count=1