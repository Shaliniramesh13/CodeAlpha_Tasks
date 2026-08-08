-- ==================================================================
-- AI Chatbot - Sample FAQ Training Data
-- Run this after schema.sql to give the bot an initial knowledge base.
-- Feel free to edit / add more rows to further "train" the chatbot.
-- ==================================================================

USE chatbot_db;

INSERT INTO faqs (question, keywords, answer, category) VALUES
('What are your business hours?',
 'hours,open,close,timing,available,schedule',
 'We are open Monday to Saturday, 9 AM to 8 PM. We are closed on Sundays and public holidays.',
 'General'),

('How can I contact customer support?',
 'contact,support,help,phone,email,reach',
 'You can reach our support team at support@example.com or call us at +1-800-555-0199.',
 'Support'),

('What payment methods do you accept?',
 'payment,pay,card,credit,debit,upi,method',
 'We accept credit/debit cards, UPI, net banking, and popular digital wallets like PayPal and Google Pay.',
 'Payments'),

('How do I track my order?',
 'track,order,shipment,delivery,status,parcel',
 'You can track your order anytime from the "My Orders" section using the tracking ID sent to your email.',
 'Orders'),

('What is your return policy?',
 'return,refund,exchange,policy,replace',
 'We offer a 7-day easy return policy on most items. Products must be unused and in original packaging.',
 'Returns'),

('How long does shipping take?',
 'shipping,delivery,time,ship,days,duration',
 'Standard shipping takes 3-5 business days. Express shipping is available and takes 1-2 business days.',
 'Shipping'),

('Do you offer international shipping?',
 'international,abroad,overseas,worldwide,ship',
 'Yes, we ship to over 50 countries. International delivery typically takes 7-14 business days.',
 'Shipping'),

('How do I reset my password?',
 'password,reset,forgot,login,account,change',
 'Click "Forgot Password" on the login page, enter your registered email, and follow the reset link sent to you.',
 'Account'),

('How do I create an account?',
 'create,register,signup,account,new,join',
 'Click the "Sign Up" button on the top right of our website and fill in your details to create a free account.',
 'Account'),

('What is your pricing plan?',
 'price,pricing,cost,plan,subscription,fee',
 'We offer flexible pricing plans starting at $9.99/month. Check our Pricing page for full plan comparisons.',
 'Pricing'),

('Can I cancel my subscription anytime?',
 'cancel,subscription,stop,unsubscribe,plan',
 'Yes, you can cancel your subscription anytime from your Account Settings with no cancellation fee.',
 'Pricing'),

('Do you offer a free trial?',
 'free,trial,demo,test,try',
 'Yes! We offer a 14-day free trial with full access to all premium features, no credit card required.',
 'Pricing'),

('Is my personal data secure?',
 'data,security,privacy,safe,secure,protection',
 'Absolutely. We use industry-standard 256-bit encryption and never share your data with third parties.',
 'Security'),

('How do I update my billing information?',
 'billing,update,payment,card,information,change',
 'Go to Account Settings > Billing to update your card details or billing address at any time.',
 'Payments'),

('What products or services do you offer?',
 'products,services,offer,catalog,sell',
 'We offer a range of digital products and subscription services designed to help businesses grow online.',
 'General'),

('Where are you located?',
 'location,address,office,located,where',
 'Our headquarters is located in New York, USA, with support teams available worldwide.',
 'General'),

('How do I file a complaint?',
 'complaint,issue,problem,report,dissatisfied',
 'We are sorry to hear that. Please email complaints@example.com with your order ID and we will resolve it within 48 hours.',
 'Support'),

('Do you have a mobile app?',
 'mobile,app,android,ios,download',
 'Yes, our mobile app is available for free on both the Google Play Store and Apple App Store.',
 'General'),

('Can I get a discount or coupon code?',
 'discount,coupon,code,offer,promo,sale',
 'Sign up for our newsletter to receive exclusive discount codes and early access to sales!',
 'Payments'),

('How do I speak to a human agent?',
 'human,agent,representative,person,live chat,talk',
 'Type "talk to agent" anytime, or call our helpline at +1-800-555-0199 to speak with a live support representative.',
 'Support');
