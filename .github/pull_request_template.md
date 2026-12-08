## What and why

<!-- One paragraph: which user story or which part of the build this serves. -->

## Use case

- [ ] UC…

## How it was done

<!-- The classes added or changed, and anything a reviewer should look at twice. -->

## Demo

<!-- A GIF or a numbered click path. -->

## Clean Architecture checklist

- [ ] no `entity` or `use_case` file imports Swing, JSON, okhttp, `data_access`, `view`, `interface_adapter` or `app`
- [ ] the interactor depends only on its own boundary interfaces
- [ ] the Dependency Rule test passes

## Quality checklist

- [ ] `mvn verify` passes, including Checkstyle
- [ ] new tests, and they fail without the change
- [ ] the demo path still works from a cold start

## Rubric impact

<!-- Which row this pulls up, for example "Data Persistence: load path". -->
