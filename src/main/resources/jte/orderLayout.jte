@param String title
@param gg.jte.Content user
@param gg.jte.Content detail

<!doctype html>
<html lang="en">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${title}</title>
        <style>
            body {
                margin: 0;
                font-family: Arial, sans-serif;
                color: #222;
            }

            header {
                background-color: #f8f9fa;
                padding: 20px;
                display: flex;
                justify-content: space-between;
                align-items: center;
            }

            header h1 {
                margin: 0;
                font-size: 24px;
            }

            a {
                color: #2463eb;
            }

            main {
                width: 80%;
                margin: 60px auto;
                padding: 20px;
                border: 1px solid #ddd;
                border-radius: 8px;
            }

            h2 {
                margin-bottom: 8px;
            }

            table {
                width: 100%;
                border-collapse: collapse;
                margin-bottom: 20px;
            }

            th, td {
                text-align: left;
                padding: 12px;
                border-bottom: 1px solid #ddd;
            }

            tbody tr:nth-child(odd) {
                background-color: #f2f2f2;
            }

            footer {
                padding: 20px;
            }
        </style>
    </head>
    <body>
        <header>
            <h1>Online Orders</h1>
            <a href="/logout">Log Out</a>
        </header>

        <main>
            ${user}
            ${detail}
        </main>

        <footer>
            <p>&copy; 2026 Online Orders</p>
        </footer>
    </body>
</html>