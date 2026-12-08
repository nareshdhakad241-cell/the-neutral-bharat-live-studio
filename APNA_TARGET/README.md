# APNA TARGET — Web Portal Preview

This is a separate folder inside the existing repository. Existing project files are not modified.

## Preview
Open `index.html` in a browser.

## Netlify deployment
In Netlify, import the GitHub repository and set:
- Base directory: `APNA_TARGET`
- Publish directory: `.`
- Build command: leave empty

This is currently a front-end preview only. Authentication, live content, test scoring, paid access and payment verification require the Supabase backend and security rules before production use.
