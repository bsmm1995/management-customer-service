export * from './billing.service';
import { BillingService } from './billing.service';
export * from './customers.service';
import { CustomersService } from './customers.service';
export * from './identity.service';
import { IdentityService } from './identity.service';
export * from './queue.service';
import { QueueService } from './queue.service';
export const APIS = [BillingService, CustomersService, IdentityService, QueueService];
