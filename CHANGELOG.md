# 📦 Changelog

This file tracks all notable changes to this repository, following
the [Keep a Changelog](https://keepachangelog.com/en/1.0.0/) format
and [Conventional Commits](https://www.conventionalcommits.org/) standard.

---

## [Unreleased]

- **The database is no longer emptied at each startup**
    - The XXI, CASOC and CASOL catalogs are loaded once, when missing: the identifiers of the skills
      no longer change at each restart, and the imported ROME 4 skills are kept.
    - They are loaded whatever `seeder.enabled`, which is no longer read, like
      `opensearch.reindex.enabled`: the index is already rebuilt when it does not match the database.

## [v1.0.0] - 2025-10-30

- Initial version, repository initialization.
- Add database missing indexes on external_skill, external_skill_category and rome_4_version.