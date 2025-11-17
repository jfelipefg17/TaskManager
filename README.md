# Infinite Task Leveling 2025
This is just a compilation of helpful resources I wanted to throw together. Please add more as you start to build out your features! We want to be able to understand what code everyone else is writing!
## Learning Resources
[Introduction to Vue.js](https://vuejs.org/guide/introduction.html)
## Frontend Overview
Vue components are a little bit like custom, functional HTML tags. They consist of three parts: a `script` tag, a `template` tag, and a `style` tag.
- The `script` tag is where the TypeScript goes - all the stuff that gives the component functionality.
- The `template` tag is where the basic HTML goes, but Vue lets you put special expressions in that let you control the appearance of the HTML with variables from the `script` tag.
- The `style` tag is just basic styling like with HTML, nothing too surprising. 

`frontend/src` is the directory where all the frontend stuff is stored. It is organized into these subdirectories:
- `components` will contain Vue components in several subfolders (categorized neatly according to their purpose!).
- `router` contains the app router, which maps URLs to app pages.
- `stores` contain Pinia stores, which are used to synchronized related data across multiple components.

When the development server is running, any changes you make to Vue components will be reflected in the app - no reload necessary! However, if you're working with Pinia and you make changes to a store, you might have to clear your browser cache for the changes to be relfected in the browser.
## Useful Commands
- `npm install`: gets you set up to run Vue on your computer. You'll need the latest version of Node.js.
- `npm run dev`: runs the Vue frontend server. Note that you have to be _inside_ the `frontend` directory for this to work.
- `npm update`: if other team members update `package-lock.json` and you end up missing packages on your end, running this command should get you up-to-date. This is probably the command you should run to get the app set up on your computer.
## Helpful Guidelines
- Please work on each user story in a separate branch and then merge that branch to `main` once the feature is complete