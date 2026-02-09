import React, { Component } from 'react';
import { Container, Table, Button, Alert } from 'reactstrap';
import AppNavbar from './AppNavbar';
import { Link } from 'react-router-dom';
import './App.css';  // Ensure this file is imported to apply the CSS styles

class GroupView extends Component {

    constructor(props) {
        super(props);
        this.state = {
            group: {
                name: '',
                expenses: [],
                users: []
            },
            balance: {
                totalAmount: 0.00,
                currency: '',
                balanceSheet: {}
            },
            loading: false,
            emailSent: false,
            emailError: false,
            selectedCurrency: '',
            conversionRates: {}
        };
    }

    async componentDidMount() {
        await this.fetchGroupDetails();
        await this.fetchBalanceDetails();
        this.setState({ selectedCurrency: this.state.balance.currency });
        this.fetchConversionRates();
    }

    fetchConversionRates = async () => {
        // Replace 'your-api-key' with a real API key from a currency conversion API service
        const response = await fetch(`https://v6.exchangerate-api.com/v6/1bc3c978b3492384a2992599/latest/${this.state.balance.currency}`);
        const data = await response.json();
        this.setState({ conversionRates: data.conversion_rates });
    }

    handleCurrencyChange = (event) => {
        this.setState({ selectedCurrency: event.target.value });
    }

    fetchGroupDetails = async () => {
        const { id } = this.props.match.params;

        // Fetch group details
        const groupResponse = await fetch(`/groups/${id}`);
        if (groupResponse.ok) {
            const group = await groupResponse.json();
            this.setState({ group });
        } else {
            console.error('Failed to fetch group details');
        }
    }

    fetchBalanceDetails = async () => {
        const { id } = this.props.match.params;

        // Fetch balance details
        const balanceResponse = await fetch(`/balances?groupId=${id}`);
        if (balanceResponse.ok) {
            const balance = await balanceResponse.json();
            this.setState({ balance });
        } else {
            console.error('Failed to fetch balance details');
        }
    }

    sendBalanceToEmail = async () => {
        const { id } = this.props.match.params;
        this.setState({ loading: true, emailSent: false, emailError: false });

        try {
            const response = await fetch(`/email?groupId=${id}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (response.ok) {
                this.setState({ emailSent: true });
            } else {
                this.setState({ emailError: true });
            }
        } catch (error) {
            console.error('fail to send email:', error);
            this.setState({ emailError: true });
        } finally {
            this.setState({ loading: false });
        }
    }

    deleteExpense = async (expenseId) => {
        const { id } = this.props.match.params;

        try {
            const response = await fetch(`/expenses/${expenseId}`, {
                method: 'DELETE'
            });

            if (response.ok) {
                await this.fetchGroupDetails();
                await this.fetchBalanceDetails();
            } else {
                console.error('Failed to delete expense');
            }
        } catch (error) {
            console.error('Error deleting expense:', error);
        }
    }

    render() {
        const { group, balance, loading, emailSent, emailError, selectedCurrency, conversionRates } = this.state;

        const currencies = Object.keys(conversionRates).map(currency => (
            <option key={currency} value={currency}>{currency}</option>
        ));

        // Conversion logic
        const convertAmount = (amount) => {
            return (amount * (conversionRates[selectedCurrency] || 1)).toFixed(2);
        };

        const expenseList = group.expenses.map(expense => (
            <tr className="transparent" key={expense.id}>
                <td className="transparent">{expense.note}</td>
                <td className="transparent">{convertAmount(expense.amount)} {selectedCurrency}</td>
                <td className="transparent">{expense.payer.username}</td>
                <td className="transparent">{new Date(expense.createdAt).toLocaleString()}</td>
                <td className="transparent">
                    <Button color="primary" tag={Link} to={`/expensesEdit/${expense.id}`}>Редагувати</Button>
                    <Button color="danger" onClick={() => this.deleteExpense(expense.id)}>Видалити</Button>{' '}
                </td>
            </tr>
        ));

        const userList = group.users.map(user => (
            <tr className="transparent" key={user.id}>
                <td className="transparent">{user.username}</td>
                <td className="transparent">{user.email}</td>
            </tr>
        ));

        const balanceSheet = Object.keys(balance.balanceSheet).map(payer => (
            <div key={payer}>
                <h5>{payer}</h5>
                <ul>
                    {Object.keys(balance.balanceSheet[payer]).map(receiver => {
                        const amount = balance.balanceSheet[payer][receiver];
                        const convertedAmount = convertAmount(amount);
                        const balanceClass = amount < 0 ? 'negative-balance' : 'positive-balance';
                        const expenseState = amount < 0 ? 'заборгований користувачу' : 'очікує борг від користувача';
                        return (
                            <li key={receiver} className={balanceClass}>
                                {expenseState} {receiver} {Math.abs(convertedAmount)} {selectedCurrency}
                            </li>
                        );
                    })}
                </ul>
            </div>
        ));

        return (
            <div>
                <AppNavbar />
                <Container fluid>
                    <Button color="secondary" tag={Link} to="/groups">Назад у список груп</Button>
                    <h3 className="center-text">{group.name}</h3>
                    <h4>Баланс</h4>
                    <div className="transparent01">
                    <p>Загальні витрати: {convertAmount(balance.totalAmount)} {selectedCurrency}</p>
                    <div>{balanceSheet}</div>
                    </div>
                    <section>
                        Виберіть валюту для конвертації  <select className="transparent01" value={selectedCurrency} onChange={this.handleCurrencyChange}>
                        {currencies}
                        </select>
                     </section>
                    <Button className="indent-button" color="primary" onClick={this.sendBalanceToEmail} disabled={loading}>
                        {loading ? 'Відправка...' : 'Відправити баланс на імейл'}
                    </Button>
                    {emailSent && <Alert color="success" className="mt-3">Баланс надіслано на електронну пошту!</Alert>}
                    {emailError && <Alert color="danger" className="mt-3">е вдалося надіслати баланс на електронну пошту.</Alert>}
                    <h4>Витрати</h4>
                    <Button color="success" tag={Link} to={`/groupsAddExpense/${this.props.match.params.id}`}>Додати витрату</Button>
                    <Table className="mt-4">
                        <thead>
                            <tr>
                                <th className="transparent01" width="20%">Опис</th>
                                <th className="transparent01" width="20%">Сума</th>
                                <th className="transparent01" width="20%">Хто платив</th>
                                <th className="transparent01" width="20%">Дата</th>
                                <th className="transparent01" width="20%">Дії</th>
                            </tr>
                        </thead>
                        <tbody>
                            {expenseList}
                        </tbody>
                    </Table>
                    <h4>Користувачі</h4>
                    <Table className="mt-4">
                        <thead>
                            <tr>
                                <th className="transparent01">Імʼя</th>
                                <th className="transparent01">Імейл</th>
                            </tr>
                        </thead>
                        <tbody>
                            {userList}
                        </tbody>
                    </Table>
                </Container>
            </div>
        );
    }
}

export default GroupView;
