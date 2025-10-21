const sgMail = require('@sendgrid/mail');


sgMail.setApiKey(process.env.SENDGRID_API_KEY);

module.exports = async function (context, req) {
    context.log('Stock alert function triggered');
    
    try {
        // Validate request body
        if (!req.body) {
            context.log('Error: No request body provided');
            context.res = {
                status: 400,
                body: { error: 'Request body is required' }
            };
            return;
        }

        const { productId, productName, currentStock } = req.body;

        // Validate required fields
        if (!productId || !productName || typeof currentStock !== 'number') {
            context.log('Error: Invalid input data', { productId, productName, currentStock });
            context.res = {
                status: 400,
                body: { error: 'Invalid input: productId (string), productName (string), and currentStock (number) are required' }
            };
            return;
        }

        // Validate currentStock is non-negative
        if (currentStock < 0) {
            context.log('Error: Negative stock value', { currentStock });
            context.res = {
                status: 400,
                body: { error: 'currentStock must be a non-negative number' }
            };
            return;
        }

        context.log('Validated input data', { productId, productName, currentStock });

        // Prepare email content
        const adminEmail = process.env.ADMIN_EMAIL;
        if (!adminEmail) {
            context.log('Error: ADMIN_EMAIL environment variable not set');
            context.res = {
                status: 500,
                body: { error: 'Server configuration error' }
            };
            return;
        }

        const msg = {
            to: adminEmail,
            from: adminEmail, // SendGrid requires verified sender
            subject: `Stock Alert: ${productName} - Low Stock Warning`,
            text: `Product ID: ${productId}\nProduct Name: ${productName}\nCurrent Stock: ${currentStock}\n\nPlease restock this item soon.`,
            html: `
                <h2>Stock Alert</h2>
                <p><strong>Product ID:</strong> ${productId}</p>
                <p><strong>Product Name:</strong> ${productName}</p>
                <p><strong>Current Stock:</strong> ${currentStock}</p>
                <p>Please restock this item soon.</p>
            `
        };

        // Send email
        await sgMail.send(msg);
        context.log('Email sent successfully to', adminEmail);

        // Return success response
        context.res = {
            status: 200,
            body: {
                message: 'Stock alert email sent successfully',
                productId,
                productName,
                currentStock
            }
        };

    } catch (error) {
        context.log('Error processing stock alert:', error);

        // Handle SendGrid errors specifically
        if (error.response) {
            context.log('SendGrid error response:', error.response.body);
        }

        context.res = {
            status: 500,
            body: { error: 'Internal server error' }
        };
    }
};